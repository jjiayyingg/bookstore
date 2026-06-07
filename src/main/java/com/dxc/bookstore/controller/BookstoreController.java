package com.dxc.bookstore.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.dxc.bookstore.request.BookRequest;
import com.dxc.bookstore.response.BookResponse;
import com.dxc.bookstore.service.BookstoreService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookstore")
public class BookstoreController {

    private final BookstoreService bookstoreService;
    
    public BookstoreController(BookstoreService bookstoreService) {
        this.bookstoreService = bookstoreService;
    }

    /**
     * Get a list of books. Can filter by title, or author, or both. If no filters provided, return all books.
     * @param title
     * @param author
     * @return List of BookResponse object
     */
    @GetMapping("/books")
    public ResponseEntity<List<BookResponse>> getBooks(@RequestParam(required = false) String title, 
                                                        @RequestParam(required = false) String author) {
        List<BookResponse> response = bookstoreService.getBooks(title, author);
        return ResponseEntity.ok(response);
    }

    /**
     * Add a new book.
     * @param request BookRequest object containing all required book details
     * @return BookResponse object containing the created book details
     */
    @PostMapping("/books")
    public ResponseEntity<BookResponse> addBook(@Valid @RequestBody BookRequest request) {
        BookResponse response = bookstoreService.addBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Update an existing book specified by its ISBN in the path variable.
     * @param isbn ISBN of the existing book to update
     * @param request BookRequest object containing all updated book details
     * @return BookResponse object containing the updated book details
     */
    @PutMapping("/books/{isbn}")
    public ResponseEntity<BookResponse> updateBook(@PathVariable String isbn, @Valid @RequestBody BookRequest request) {
        BookResponse response = bookstoreService.updateBook(isbn, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Delete an existing book specified by its ISBN in the path variable.
     * @param isbn ISBN of the existing book to delete
     * @return not content
     */
    @DeleteMapping("/books/{isbn}")
    public ResponseEntity<Void> deleteBook(@PathVariable String isbn) {
        bookstoreService.deleteBook(isbn);
        return ResponseEntity.noContent().build();
    }
}