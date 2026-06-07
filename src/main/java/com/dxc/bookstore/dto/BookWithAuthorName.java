package com.dxc.bookstore.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BookWithAuthorName {
    private Long bookId;
    private String isbn;
    private String title;
    private String author;
    private Integer year;
    private BigDecimal price;
    private String genre;
}
