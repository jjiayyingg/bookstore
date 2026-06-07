package com.dxc.bookstore.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dxc.bookstore.dto.BookWithAuthorName;
import com.dxc.bookstore.entity.Author;
import com.dxc.bookstore.entity.Book;
import com.dxc.bookstore.entity.BookAuthor;
import com.dxc.bookstore.entity.BookAuthorId;
import com.dxc.bookstore.exception.BookAlreadyExistsException;
import com.dxc.bookstore.exception.BookNotFoundException;
import com.dxc.bookstore.mapper.AuthorMapper;
import com.dxc.bookstore.mapper.BookMapper;
import com.dxc.bookstore.repository.AuthorRepository;
import com.dxc.bookstore.repository.BookAuthorRepository;
import com.dxc.bookstore.repository.BookRepository;
import com.dxc.bookstore.request.AuthorRequest;
import com.dxc.bookstore.request.BookRequest;
import com.dxc.bookstore.response.BookResponse;

@Service
public class BookstoreService {

    // Repo
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BookAuthorRepository bookAuthorRepository;

    // Mapper
    private final BookMapper bookMapper;
    private final AuthorMapper authorMapper;

    public BookstoreService(BookRepository bookRepository, AuthorRepository authorRepository, 
        BookAuthorRepository bookAuthorRepository, BookMapper bookMapper, AuthorMapper authorMapper) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.bookAuthorRepository = bookAuthorRepository;
        this.bookMapper = bookMapper;
        this.authorMapper = authorMapper;
    }
    
    /**
     * Get a list of books. Filters passed from controller.
     * @param title
     * @param author
     * @return List of BookResponse object
     */
    public List<BookResponse> getBooks(String title, String author) {

        if (title != null && author != null) {
            return getBookByTitleAndAuthor(title, author);
        } else if (title != null) {
            return getBooksByTitle(title);
        } else if (author != null) {
            return getBooksByAuthor(author);
        } else {
            return getAllBooks();
        }
    }
    
    /**
     * Get a list of all books.
     * @return List of BookResponse object
     */
    public List<BookResponse> getAllBooks() {

        List<BookWithAuthorName> books = bookRepository.findAllBooksWithAuthorNameOrderByBookId();
        List<BookResponse> responses = consolidateAuthorsForEachBook(books);

        return responses;
    }
    
    /**
     * Get a list of books by title.
     * @param title Title of the book
     * @return List of BookResponse object
     */
    public List<BookResponse> getBooksByTitle(String title) {

        List<BookWithAuthorName> books = bookRepository.findBooksByTitleWithAuthorNameOrderByBookId(title);
        List<BookResponse> responses = consolidateAuthorsForEachBook(books);

        return responses;
    }

    /**
     * Get a list of books by author.
     * @param author Author of the book
     * @return List of BookResponse object
     */
    public List<BookResponse> getBooksByAuthor(String author) {

        List<BookWithAuthorName> books = bookRepository.findBooksByAuthorWithAuthorNameOrderByBookId(author);
        List<BookResponse> responses = consolidateAuthorsForEachBook(books);

        return responses;
    }
    
    /**
     * Get a list of books by title and author (exact match).
     * @param title Title of the book
     * @param author Author of the book
     * @return List of BookResponse object
     */
    public List<BookResponse> getBookByTitleAndAuthor(String title, String author) {

        List<BookWithAuthorName> books = bookRepository.findBooksByTitleAndAuthorWithAuthorNameOrderByBookId(title, author);
        List<BookResponse> responses = consolidateAuthorsForEachBook(books);

        return responses;
    }

    /**
     * Add a new book.
     * @param request BookRequest object containing all required book details
     * @return BookResponse object containing the created book details
     */
    @Transactional
    public BookResponse addBook(BookRequest request) {

        bookRepository.findByIsbn(request.getIsbn())
            .ifPresent(book -> {
                throw new BookAlreadyExistsException(
                    "Book with ISBN " + request.getIsbn() + " already exists");
            });

        // save book
        Book book = bookMapper.toEntity(request);
        Book savedBook = bookRepository.save(book);

        List<String> authorNames = new ArrayList<>();

        // check authors
        for (AuthorRequest authorReq : request.getAuthors()) {

            // see if author already exists
            Author savedAuthor = authorRepository.findByNameAndBirthday(authorReq.getName(), 
            authorReq.getBirthday()).orElse(null);

            // create and save new author if not yet exist
            if (savedAuthor == null) {
                Author author = authorMapper.toEntity(authorReq);
                savedAuthor = authorRepository.save(author);
            }
            
            BookAuthor bookAuthor = new BookAuthor(new BookAuthorId(savedAuthor.getId(), savedBook.getId()));
            bookAuthorRepository.save(bookAuthor);

            authorNames.add(savedAuthor.getName());
        }

        // map to response
        return bookMapper.toResponse(savedBook, authorNames);
    }

    /**
     * Update an existing book specified by its ISBN.
     * @param isbn ISBN of the existing book to update
     * @param request BookRequest object containing all updated book details
     * @return BookResponse object containing the updated book details
     */
    @Transactional
    public BookResponse updateBook(String isbn, BookRequest request) {

        // see if the book exists
        Book book = bookRepository.findByIsbn(isbn)
            .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found"));
        
        // update to new values
        book = bookMapper.toEntity(book, request);

        // save book
        bookRepository.save(book);

        // get existing book author relations
        List<BookAuthor> existingBookAuthors = bookAuthorRepository.findByIdBookId(book.getId());

        Set<Long> existingAuthorIds = existingBookAuthors.stream()
        .map(bookAuthor -> bookAuthor.getId().getAuthorId()).collect(Collectors.toSet());
        
        // check authors in request
        List<Author> authors = new ArrayList<>();
        List<String> authorNames = new ArrayList<>();

        for (AuthorRequest authorReq : request.getAuthors()) {

            // see if author already exists
            Author author = authorRepository.findByNameAndBirthday(authorReq.getName(), 
            authorReq.getBirthday()).orElse(null);

            // create and save new author if not yet exist
            if (author == null) {
                author = authorMapper.toEntity(authorReq);
                author = authorRepository.save(author);
            }

            authors.add(author);
            authorNames.add(author.getName());
        }

        Set<Long> requestAuthorIds = authors.stream().map(Author::getId).collect(Collectors.toSet());

        // new book author relations to save: in request but not in existing
        Set<Long> authorsToAdd = new HashSet<>(requestAuthorIds);
        authorsToAdd.removeAll(existingAuthorIds);

        for (Long authorId : authorsToAdd) {
            BookAuthor bookAuthor = new BookAuthor(new BookAuthorId(authorId, book.getId()));
            bookAuthorRepository.save(bookAuthor);
        }

        // book author relations to delete: in existing but not in request
        Set<Long> authorsToDelete = new HashSet<>(existingAuthorIds);
        authorsToDelete.removeAll(requestAuthorIds);
        
        for (Long authorId : authorsToDelete) {
            bookAuthorRepository.deleteById(new BookAuthorId(authorId, book.getId()));
        }

        // map to response
        return bookMapper.toResponse(book, authorNames);
    }

    /**
     * Delete an existing book specified by its ISBN.
     * @param isbn ISBN of the existing book to delete
     */
    @Transactional
    public void deleteBook(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
            .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found"));
        bookRepository.delete(book);
    }

    /**
     * Consolidates the list of authors for each book.
     * BookWithAuthorName is a row returned from repository query where each row 
     * contains book details and a single author name. 
     * E.g. a book with 3 authors will return 3 BookWithAuthorName rows, each with a different author name.
     * This method consolidates the authors for each book into a single 
     * BookResponse object with a list of author names.
     * @return List of BookResponse object
     */
    private List<BookResponse> consolidateAuthorsForEachBook(List<BookWithAuthorName> books) {

        List<BookResponse> responses = new ArrayList<>();

        Long lastBookId = null;
        BookResponse bookResponse = null;
        List<String> authors = new ArrayList<>();

        if (books != null && !books.isEmpty()) {

            for (BookWithAuthorName book : books) {
                
                // first book
                if (bookResponse == null || lastBookId == null) {
                    bookResponse = bookMapper.toResponse(book.getTitle(), book.getIsbn(), 
                    new ArrayList<>(), book.getYear(), book.getGenre(), book.getPrice());
                    authors.add(book.getAuthor());
                    lastBookId = book.getBookId();
                
                // same book, add current author to same response
                } else if (book.getBookId().equals(lastBookId)) {
                    authors.add(book.getAuthor());
                    
                // different book
                } else {
                    // save previous book and authors
                    bookResponse.setAuthors(authors);
                    responses.add(bookResponse);

                    // reset and create new book response
                    bookResponse = bookMapper.toResponse(book.getTitle(), book.getIsbn(), 
                    new ArrayList<>(), book.getYear(), book.getGenre(), book.getPrice());
                    authors = new ArrayList<>();
                    authors.add(book.getAuthor());
                }

                lastBookId = book.getBookId();
            }

            // last book
            if (bookResponse != null) {
                bookResponse.setAuthors(authors);
                responses.add(bookResponse);
            }
        }

        return responses;
    }
}
