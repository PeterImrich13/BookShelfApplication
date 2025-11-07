package com.example.bookshelf.book;

import com.example.bookshelf.author.Author;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    @Test
    void testGetAllBooksPaged() throws Exception {
        Book b1 = new Book();
        b1.setId(1L);
        b1.setTitle("Book One");

        Book b2 = new Book();
        b2.setId(2L);
        b2.setTitle("Book Two");

        Page<Book> page = new PageImpl<>(List.of(b1, b2), PageRequest.of(0, 2), 2);

        when(bookService.getAllBooks(any())).thenReturn(page);

        mockMvc.perform(get("/api/books?page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Book One"));
    }

    @Test
    void testGetBookById() throws Exception {
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Lord of the rings");

        when(bookService.getBookById(1L)).thenReturn(book);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Lord of the rings"));
    }

    @Test
    void testCreateBook() throws Exception {
        BookDto dto = new BookDto("Harry Potter", "1234567890123", 1997, 13.13, 1L);

        Author author = new Author();
        author.setId(1L);
        author.setName("J.K. Rowling");

        Book saved = new Book();
        saved.setId(10L);
        saved.setTitle(dto.title());
        saved.setIsbn(dto.isbn());
        saved.setPublishYear(dto.publishYear());
        saved.setPrice(dto.price());
        saved.setAuthor(author);

        when(bookService.createBook(any(BookDto.class))).thenReturn(saved);

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/books/10"))
                .andExpect(jsonPath("$.title").value("Harry Potter"))
                .andExpect(jsonPath("$.author.name").value("J.K. Rowling"));
    }

    @Test
    void testUpdateBook () throws Exception {
        BookDto dto = new BookDto("Harry Potter and the prisoner of Azkaban", "9876543210987", 1998, 13.33, 1L);

        Author author = new Author();
        author.setId(1L);
        author.setName("J. K. Rowling");

        Book updated = new Book();
        updated.setId(5L);
        updated.setTitle(dto.title());
        updated.setIsbn(dto.isbn());
        updated.setPublishYear(dto.publishYear());
        updated.setPrice(dto.price());
        updated.setAuthor(author);

        when(bookService.updateBook(eq(5L), any(BookDto.class))).thenReturn(updated);

        mockMvc.perform(put("/api/books/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Harry Potter and the prisoner of Azkaban"))
                .andExpect(jsonPath("$.isbn").value("9876543210987"));
    }

    @Test
    void testDeleteBook() throws Exception {
        mockMvc.perform(delete("/api/books/5"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testValidationErrorOnCreate() throws Exception {
        BookDto invalid = new BookDto("Invalid", "123", 1000, -5.0, 1L);

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }}
