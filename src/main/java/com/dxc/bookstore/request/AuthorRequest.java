package com.dxc.bookstore.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AuthorRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @Size(min = 8, max = 8, message = "Birthday must be in the format YYYYMMDD")
    @NotBlank(message = "Birthday is required")
    private String birthday; // format: YYYYMMDD, eg. 20250101
}
