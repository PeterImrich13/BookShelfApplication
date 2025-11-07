package com.example.bookshelf.author;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(AuthorController.class)
public class AuthorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthorService authorservice;

    @Test
    void testGetAllAuthors() throws Exception {
        Author a1 = new Author();
        a1.setId(1L);
        a1.setName("Author One");

        Author a2 = new Author();
        a2.setId(2L);
        a2.setName("Author Two");

        when(authorservice.getAllAuthors()).thenReturn(Arrays.asList(a1, a2));

        mockMvc.perform(get("/api/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Author One"));
    }

    @Test
    void testGetAuthorByID() throws Exception {
        Author a1 = new Author();
        a1.setId(1L);
        a1.setName("J.K. Rowling");

        when(authorservice.getAuthorById(1L)).thenReturn(a1);

        mockMvc.perform(get("/api/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("J.K. Rowling"));
    }
    @Test
    void testCreateAuthor() throws Exception {
        AuthorDto dto = new AuthorDto("J.K. Rowling", "rowling@example.com", 1995);
        Author saved = new Author();
        saved.setId(1L);
        saved.setName(dto.name());
        saved.setEmail(dto.email());
        saved.setBirthYear(dto.birthYear());

        when(authorservice.createAuthor(any(AuthorDto.class))).thenReturn(saved);

        mockMvc.perform(post("/api/authors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/authors/1"))
                .andExpect(jsonPath("$.name").value("J.K. Rowling"))
                .andExpect(jsonPath("$.email").value("rowling@example.com"));
    }
    @Test
    void testValidationErrorOnCreate() throws Exception {
        AuthorDto invalid = new AuthorDto("", "wrongemail", 1500);

        mockMvc.perform(post("/api/authors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }
    @Test
    void testUpdateAuthor() throws Exception {
        AuthorDto dto = new AuthorDto("Updated Name", "updated@example.com", 1950);
        Author updated = new Author();
        updated.setId(1L);
        updated.setName(dto.name());
        updated.setEmail(dto.email());
        updated.setBirthYear(dto.birthYear());

        when(authorservice.updateAuthor(eq(1L), any(AuthorDto.class))).thenReturn(updated);

        mockMvc.perform(put("/api/authors/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }
    @Test
    void testDeleteAuthor() throws Exception {
        mockMvc.perform(delete("/api/authors/1"))
                .andExpect(status().isNoContent());
    }
}
