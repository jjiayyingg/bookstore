package com.dxc.bookstore.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "book_authors")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BookAuthor {

    @EmbeddedId
    private BookAuthorId id;
}