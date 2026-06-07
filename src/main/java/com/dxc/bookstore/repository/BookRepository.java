package com.dxc.bookstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.dxc.bookstore.dto.BookWithAuthorName;
import com.dxc.bookstore.entity.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    Optional<Book> findByIsbn(String isbn);

    /**
     * Find all books. Each book is returned once for each author. 
     * A book with 3 authors will return 3 rows, each with a different author name.
     * @return a list of BookWithAuthorName: books with author names, ordered by book id
     */
    @Query("""
    SELECT new com.dxc.bookstore.dto.BookWithAuthorName(
        b.id,
        b.isbn,
        b.title,
        a.name,
        b.year,
        b.price,
        b.genre
    )
    FROM Book b
    JOIN BookAuthor ba ON ba.id.bookId = b.id
    JOIN Author a ON a.id = ba.id.authorId
    ORDER BY b.id
    """)
    List<BookWithAuthorName> findAllBooksWithAuthorNameOrderByBookId();

    /**
     * Find books by title. Each book is returned once for each author. 
     * A book with 3 authors will return 3 rows, each with a different author name.
     * @return a list of BookWithAuthorName: books with author names, ordered by book id
     */
    @Query("""
    SELECT new com.dxc.bookstore.dto.BookWithAuthorName(
        b.id,
        b.isbn,
        b.title,
        a.name,
        b.year,
        b.price,
        b.genre
    )
    FROM Book b
    JOIN BookAuthor ba ON ba.id.bookId = b.id
    JOIN Author a ON a.id = ba.id.authorId
    WHERE LOWER(b.title) = LOWER(:title)
    ORDER BY b.id
    """)
    List<BookWithAuthorName> findBooksByTitleWithAuthorNameOrderByBookId(String title);

    /**
     * Find books by author name. Each book is returned once for each author. 
     * A book with 3 authors will return 3 rows, each with a different author name.
     * @return a list of BookWithAuthorName: books with author names, ordered by book id
     */
    @Query("""
    SELECT new com.dxc.bookstore.dto.BookWithAuthorName(
        b.id,
        b.isbn,
        b.title,
        allAuthors.name,
        b.year,
        b.price,
        b.genre
    )
    FROM Book b
    JOIN BookAuthor baMatch ON baMatch.id.bookId = b.id
    JOIN Author matchedAuthor ON matchedAuthor.id = baMatch.id.authorId
    JOIN BookAuthor baAll ON baAll.id.bookId = b.id
    JOIN Author allAuthors ON allAuthors.id = baAll.id.authorId
    WHERE LOWER(matchedAuthor.name) = LOWER(:authorName)
    ORDER BY b.id
    """)
    List<BookWithAuthorName> findBooksByAuthorWithAuthorNameOrderByBookId(
            String authorName);

    /**
     * Find books by title and author name. Each book is returned once for each author. 
     * A book with 3 authors will return 3 rows, each with a different author name.
     * @return a list of BookWithAuthorName: books with author names, ordered by book id
     */
    @Query("""
    SELECT new com.dxc.bookstore.dto.BookWithAuthorName(
        b.id,
        b.isbn,
        b.title,
        allAuthors.name,
        b.year,
        b.price,
        b.genre
    )
    FROM Book b
    JOIN BookAuthor baMatch ON baMatch.id.bookId = b.id
    JOIN Author matchedAuthor ON matchedAuthor.id = baMatch.id.authorId
    JOIN BookAuthor baAll ON baAll.id.bookId = b.id
    JOIN Author allAuthors ON allAuthors.id = baAll.id.authorId
    WHERE LOWER(b.title) = LOWER(:title)
      AND LOWER(matchedAuthor.name) = LOWER(:authorName)
    ORDER BY b.id
    """)
    List<BookWithAuthorName> findBooksByTitleAndAuthorWithAuthorNameOrderByBookId(
            String title,
            String authorName);
}
