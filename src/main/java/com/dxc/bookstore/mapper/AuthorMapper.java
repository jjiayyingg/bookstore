package com.dxc.bookstore.mapper;

import org.springframework.stereotype.Component;

import com.dxc.bookstore.entity.Author;
import com.dxc.bookstore.request.AuthorRequest;

@Component
public class AuthorMapper {

    public Author toEntity(AuthorRequest request) {

        Author author = new Author();

        author.setName(request.getName());
        author.setBirthday(request.getBirthday());

        return author;
    }
}
