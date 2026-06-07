package com.dxc.bookstore.entity;

import java.io.Serializable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode

public class BookAuthorId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "author_id", nullable = false)
    private long authorId;

    @Column(name = "book_id", nullable = false)
    private long bookId;
}