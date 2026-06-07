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

    @GetMapping("/books")
    public ResponseEntity<List<BookResponse>> getBooks(@RequestParam(required = false) String title, 
                                                        @RequestParam(required = false) String author) {
        List<BookResponse> response = bookstoreService.getBooks(title, author);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/books")
    public ResponseEntity<BookResponse> addBook(@Valid @RequestBody BookRequest request) {
        BookResponse response = bookstoreService.addBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/books/{isbn}")
    public ResponseEntity<BookResponse> updateBook(@PathVariable String isbn, @Valid @RequestBody BookRequest request) {
        BookResponse response = bookstoreService.updateBook(isbn, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/books/{isbn}")
    public ResponseEntity<Void> deleteBook(@PathVariable String isbn) {
        bookstoreService.deleteBook(isbn);
        return ResponseEntity.noContent().build();
    }
}