package com.dxc.bookstore.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;
import com.dxc.bookstore.entity.Book;
import com.dxc.bookstore.request.BookRequest;
import com.dxc.bookstore.response.BookResponse;

@Component
public class BookMapper {

    public BookResponse toResponse(Book book, List<String> authors) {

        BookResponse response = new BookResponse();

        response.setTitle(book.getTitle());
        response.setIsbn(book.getIsbn());
        response.setAuthors(authors);
        response.setPrice(book.getPrice());
        response.setYear(book.getYear());
        response.setGenre(book.getGenre());

        return response;
    }

    public BookResponse toResponse(String title, String isbn, List<String> authors, 
        Integer year, String genre, BigDecimal price) {

        BookResponse response = new BookResponse();

        response.setTitle(title);
        response.setIsbn(isbn);
        response.setAuthors(authors);
        response.setPrice(price);
        response.setYear(year);
        response.setGenre(genre);

        return response;
    }

    public Book toEntity(BookRequest request) {

        Book book = new Book();

        book.setTitle(request.getTitle());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setYear(request.getYear());
        book.setGenre(request.getGenre());

        return book;
    }

    public Book toEntity(Book book, BookRequest request) {

        book.setTitle(request.getTitle());
        book.setIsbn(request.getIsbn());
        book.setPrice(request.getPrice());
        book.setYear(request.getYear());
        book.setGenre(request.getGenre());

        return book;
    }
}
