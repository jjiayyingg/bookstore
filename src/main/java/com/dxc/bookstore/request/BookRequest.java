package com.dxc.bookstore.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BookRequest {
    @NotBlank(message = "ISBN is required")
    private String isbn;

    @NotBlank(message = "Title is required")
    private String title;
    
    @Valid
    @NotEmpty(message = "At least one author is required")
    private List<AuthorRequest> authors;

    @NotNull
    @Min(value = 1000, message = "Published year is required")
    private Integer year;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false, message = "Price of more than 0 is required")
    private BigDecimal price;

    @NotBlank(message = "Genre is required")
    private String genre;
}
