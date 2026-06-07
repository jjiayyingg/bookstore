package com.dxc.bookstore.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.dxc.bookstore.config.SecurityConfig;
import com.dxc.bookstore.exception.GlobalExceptionHandler;
import com.dxc.bookstore.request.AuthorRequest;
import com.dxc.bookstore.request.BookRequest;
import com.dxc.bookstore.response.BookResponse;
import com.dxc.bookstore.service.BookstoreService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(BookstoreController.class)
@Import({ SecurityConfig.class, GlobalExceptionHandler.class })
class BookstoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookstoreService bookstoreService;

    @Test
    void getBooks_noAuthentication() throws Exception {
        mockMvc.perform(get("/api/bookstore/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user", roles = { "USER" })
    void getBooks_withAuthentication() throws Exception {
        when(bookstoreService.getBooks("Clean Code", "Jane Doe")).thenReturn(List.of(
                new BookResponse("978-0-123456-47-2", "Clean Code", List.of("Jane Doe"), 2024,
                        new BigDecimal("25.99"), "Programming")));

        mockMvc.perform(get("/api/bookstore/books")
                .param("title", "Clean Code")
                .param("author", "Jane Doe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isbn").value("978-0-123456-47-2"))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].authors[0]").value("Jane Doe"));

        verify(bookstoreService).getBooks("Clean Code", "Jane Doe");
    }

    @Test
    @WithMockUser(username = "user", roles = { "USER" })
    void addBook_success() throws Exception {
        BookRequest request = validBookRequest();

        when(bookstoreService.addBook(any(BookRequest.class))).thenReturn(
                new BookResponse(request.getIsbn(), request.getTitle(), List.of("Jane Doe"),
                        request.getYear(), request.getPrice(), request.getGenre()));

        mockMvc.perform(post("/api/bookstore/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value(request.getIsbn()))
                .andExpect(jsonPath("$.title").value(request.getTitle()))
                .andExpect(jsonPath("$.authors[0]").value("Jane Doe"));

        verify(bookstoreService).addBook(any(BookRequest.class));
    }

    @Test
    @WithMockUser(username = "user", roles = { "USER" })
    void addBook_failure() throws Exception {
        BookRequest invalidRequest = new BookRequest(
                "",
                "Clean Code",
                List.of(new AuthorRequest("Jane Doe", "19900101")),
                2024,
                new BigDecimal("25.99"),
                "Programming");

        mockMvc.perform(post("/api/bookstore/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.isbn").value("ISBN is required"));

        verify(bookstoreService, never()).addBook(any(BookRequest.class));
    }

    @Test
    @WithMockUser(username = "user", roles = { "USER" })
    void updateBook_success() throws Exception {
        BookRequest request = new BookRequest(
                "978-0-123456-47-2",
                "Updated Clean Code",
                List.of(new AuthorRequest("Jane Doe", "19900101")),
                2025,
                new BigDecimal("30.99"),
                "Programming");

        when(bookstoreService.updateBook(eq("978-0-123456-47-2"), any(BookRequest.class))).thenReturn(
                new BookResponse(request.getIsbn(), request.getTitle(), List.of("Jane Doe"),
                        request.getYear(), request.getPrice(), request.getGenre()));

        mockMvc.perform(put("/api/bookstore/books/978-0-123456-47-2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value(request.getIsbn()))
                .andExpect(jsonPath("$.title").value(request.getTitle()))
                .andExpect(jsonPath("$.authors[0]").value("Jane Doe"));

        verify(bookstoreService).updateBook(eq("978-0-123456-47-2"), any(BookRequest.class));
    }

    @Test
    @WithMockUser(username = "user", roles = { "USER" })
    void updateBook_failure() throws Exception {
        BookRequest invalidRequest = new BookRequest(
                "",
                "Updated Clean Code",
                List.of(new AuthorRequest("Jane Doe", "19900101")),
                2025,
                new BigDecimal("30.99"),
                "Programming");

        mockMvc.perform(put("/api/bookstore/books/978-0-123456-47-2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.isbn").value("ISBN is required"));

        verify(bookstoreService, never()).updateBook(any(), any(BookRequest.class));
    }

    @Test
    @WithMockUser(username = "user", roles = { "USER" })
    void deleteBook_withUserRole() throws Exception {
        mockMvc.perform(delete("/api/bookstore/books/978-0-123456-47-2"))
                .andExpect(status().isForbidden());

        verify(bookstoreService, never()).deleteBook(any());
    }

    @Test
    @WithMockUser(username = "admin", roles = { "ADMIN" })
    void deleteBook_withAdminRole() throws Exception {
        mockMvc.perform(delete("/api/bookstore/books/978-0-123456-47-2"))
                .andExpect(status().isNoContent());

        verify(bookstoreService).deleteBook(eq("978-0-123456-47-2"));
    }

    private BookRequest validBookRequest() {
        return new BookRequest(
                "978-0-123456-47-2",
                "Clean Code",
                List.of(new AuthorRequest("Jane Doe", "19900101")),
                2024,
                new BigDecimal("25.99"),
                "Programming");
    }
}
