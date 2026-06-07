package com.dxc.bookstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

@ExtendWith(MockitoExtension.class)
class BookstoreServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private BookAuthorRepository bookAuthorRepository;

    private BookstoreService bookstoreService;

    @BeforeEach
    void setUp() {
        bookstoreService = new BookstoreService(
                bookRepository,
                authorRepository,
                bookAuthorRepository,
                new BookMapper(),
                new AuthorMapper());
    }

    @Test
    void getAllBooks() {
        when(bookRepository.findAllBooksWithAuthorNameOrderByBookId()).thenReturn(List.of(
                new BookWithAuthorName(1L, "978-1", "Book A", "Author 1", 2020, new BigDecimal("10.50"), "Fiction"),
                new BookWithAuthorName(1L, "978-1", "Book A", "Author 2", 2020, new BigDecimal("10.50"), "Fiction"),
                new BookWithAuthorName(2L, "978-2", "Book B", "Author 3", 2021, new BigDecimal("12.00"), "Drama")));

        List<BookResponse> result = bookstoreService.getAllBooks();

        assertEquals(2, result.size());
        assertEquals("978-1", result.get(0).getIsbn());
        assertEquals(List.of("Author 1", "Author 2"), result.get(0).getAuthors());
        assertEquals("978-2", result.get(1).getIsbn());
        assertEquals(List.of("Author 3"), result.get(1).getAuthors());
    }

    @Test
    void getBooks_withTitleAndAuthor() {
        when(bookRepository.findBooksByTitleAndAuthorWithAuthorNameOrderByBookId("Book A", "Author 1"))
                .thenReturn(List.of(new BookWithAuthorName(1L, "978-1", "Book A", "Author 1", 2020,
                        new BigDecimal("10.50"), "Fiction")));

        List<BookResponse> result = bookstoreService.getBooks("Book A", "Author 1");

        assertEquals(1, result.size());
        assertEquals("978-1", result.get(0).getIsbn());
        verify(bookRepository).findBooksByTitleAndAuthorWithAuthorNameOrderByBookId("Book A", "Author 1");
        verify(bookRepository, never()).findBooksByTitleWithAuthorNameOrderByBookId(any());
        verify(bookRepository, never()).findBooksByAuthorWithAuthorNameOrderByBookId(any());
        verify(bookRepository, never()).findAllBooksWithAuthorNameOrderByBookId();
    }

    @Test
    void getBooks_withTitle() {
        when(bookRepository.findBooksByTitleWithAuthorNameOrderByBookId("Book A"))
                .thenReturn(List.of(new BookWithAuthorName(1L, "978-1", "Book A", "Author 1", 2020,
                        new BigDecimal("10.50"), "Fiction")));

        List<BookResponse> result = bookstoreService.getBooks("Book A", null);

        assertEquals(1, result.size());
        assertEquals("978-1", result.get(0).getIsbn());
        verify(bookRepository).findBooksByTitleWithAuthorNameOrderByBookId("Book A");
        verify(bookRepository, never()).findBooksByTitleAndAuthorWithAuthorNameOrderByBookId(any(), any());
        verify(bookRepository, never()).findBooksByAuthorWithAuthorNameOrderByBookId(any());
        verify(bookRepository, never()).findAllBooksWithAuthorNameOrderByBookId();
    }

    @Test
    void getBooks_withAuthor() {
        when(bookRepository.findBooksByAuthorWithAuthorNameOrderByBookId("Author 1"))
                .thenReturn(List.of(new BookWithAuthorName(1L, "978-1", "Book A", "Author 1", 2020,
                        new BigDecimal("10.50"), "Fiction")));

        List<BookResponse> result = bookstoreService.getBooks(null, "Author 1");

        assertEquals(1, result.size());
        assertEquals("978-1", result.get(0).getIsbn());
        verify(bookRepository).findBooksByAuthorWithAuthorNameOrderByBookId("Author 1");
        verify(bookRepository, never()).findBooksByTitleAndAuthorWithAuthorNameOrderByBookId(any(), any());
        verify(bookRepository, never()).findBooksByTitleWithAuthorNameOrderByBookId(any());
        verify(bookRepository, never()).findAllBooksWithAuthorNameOrderByBookId();
    }

    @Test
    void getBooks() {
        when(bookRepository.findAllBooksWithAuthorNameOrderByBookId())
                .thenReturn(List.of(new BookWithAuthorName(1L, "978-1", "Book A", "Author 1", 2020,
                        new BigDecimal("10.50"), "Fiction")));

        List<BookResponse> result = bookstoreService.getBooks(null, null);

        assertEquals(1, result.size());
        assertEquals("978-1", result.get(0).getIsbn());
        verify(bookRepository).findAllBooksWithAuthorNameOrderByBookId();
        verify(bookRepository, never()).findBooksByTitleAndAuthorWithAuthorNameOrderByBookId(any(), any());
        verify(bookRepository, never()).findBooksByTitleWithAuthorNameOrderByBookId(any());
        verify(bookRepository, never()).findBooksByAuthorWithAuthorNameOrderByBookId(any());
    }

    @Test
    void addBook_failure() {
        BookRequest request = validBookRequest();
        Book existing = new Book(99L, request.getIsbn(), request.getTitle(), request.getYear(), request.getPrice(), request.getGenre());
        when(bookRepository.findByIsbn(request.getIsbn())).thenReturn(Optional.of(existing));

        assertThrows(BookAlreadyExistsException.class, () -> bookstoreService.addBook(request));
    }

    @Test
    void addBook_success() {
        BookRequest request = validBookRequest();

        when(bookRepository.findByIsbn(request.getIsbn())).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenReturn(
                new Book(10L, request.getIsbn(), request.getTitle(), request.getYear(), request.getPrice(), request.getGenre()));
        when(authorRepository.findByNameAndBirthday("Jane Doe", "19900101")).thenReturn(Optional.empty());
        when(authorRepository.save(any(Author.class))).thenReturn(new Author(20L, "Jane Doe", "19900101"));

        BookResponse response = bookstoreService.addBook(request);

        assertEquals(request.getIsbn(), response.getIsbn());
        assertEquals(request.getTitle(), response.getTitle());
        assertEquals(List.of("Jane Doe"), response.getAuthors());

        verify(bookRepository).save(any(Book.class));
        verify(bookAuthorRepository).save(argThat(bookAuthor ->
            bookAuthor.getId().getAuthorId() == 20L && bookAuthor.getId().getBookId() == 10L));
    }

    @Test
    void updateBook_failure() {
        when(bookRepository.findByIsbn("missing-isbn")).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class,
                () -> bookstoreService.updateBook("missing-isbn", validBookRequest()));
    }

    @Test
    void updateBook_success() {
        BookRequest request = new BookRequest(
                "978-NEW",
                "Updated Book",
                List.of(
                        new AuthorRequest("Existing Author", "19800101"),
                        new AuthorRequest("New Linked Author", "19750101")),
                2025,
                new BigDecimal("30.00"),
                "Tech");

        Book existingBook = new Book(10L, "978-OLD", "Old", 2020, new BigDecimal("15.00"), "Old Genre");

        when(bookRepository.findByIsbn("978-OLD")).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(any(Book.class))).thenReturn(existingBook);
        when(bookAuthorRepository.findByIdBookId(10L)).thenReturn(List.of(
                new BookAuthor(new BookAuthorId(1L, 10L)),
                new BookAuthor(new BookAuthorId(2L, 10L))));

        when(authorRepository.findByNameAndBirthday("Existing Author", "19800101"))
                .thenReturn(Optional.of(new Author(2L, "Existing Author", "19800101")));
        when(authorRepository.findByNameAndBirthday("New Linked Author", "19750101"))
                .thenReturn(Optional.of(new Author(3L, "New Linked Author", "19750101")));

        BookResponse response = bookstoreService.updateBook("978-OLD", request);

        assertEquals("978-NEW", response.getIsbn());
        assertEquals(List.of("Existing Author", "New Linked Author"), response.getAuthors());

        verify(bookAuthorRepository).save(argThat(bookAuthor ->
            bookAuthor.getId().getAuthorId() == 3L && bookAuthor.getId().getBookId() == 10L));
        verify(bookAuthorRepository).deleteById(new BookAuthorId(1L, 10L));
    }

    @Test
    void deleteBook_failure() {
        when(bookRepository.findByIsbn("missing-isbn")).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> bookstoreService.deleteBook("missing-isbn"));
    }

    @Test
    void deleteBook_success() {
        Book book = new Book(77L, "978-del", "Delete Me", 2021, new BigDecimal("9.99"), "Fiction");
        when(bookRepository.findByIsbn("978-del")).thenReturn(Optional.of(book));

        bookstoreService.deleteBook("978-del");

        verify(bookRepository).delete(book);
    }

    private BookRequest validBookRequest() {
        return new BookRequest(
                "978-0-123456-47-2",
                "Book Title",
                List.of(new AuthorRequest("Jane Doe", "19900101")),
                2024,
                new BigDecimal("25.99"),
                "Programming");
    }
}
