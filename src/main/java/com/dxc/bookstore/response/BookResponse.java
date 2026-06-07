package com.dxc.bookstore.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BookResponse {
    private String isbn;
    private String title;
    private List<String> authors;
    private Integer year;
    private BigDecimal price;
    private String genre;
}
