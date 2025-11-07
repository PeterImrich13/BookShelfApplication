package com.example.bookshelf.author;


import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/authors")
public class AuthorController {
    public final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping
    public ResponseEntity<List<Author>> getAllAuthors() {
        log.info("GET /api/authors - fetching all authors");
        List<Author> authors = authorService.getAllAuthors();
        log.info("Fetched {} authors", authors.size());
        return ResponseEntity.ok(authors);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Author> getAuthorByID(@PathVariable Long id) {
        log.info("Get /api/authors/{} - fetching author details", id);
        Author author = authorService.getAuthorById(id);
        log.info("Fetched author with id {}", id);
       return ResponseEntity.ok(author);
    }

    @PostMapping
    public ResponseEntity<Author> createAuthor(@Valid @RequestBody AuthorDto dto) {
        log.info("POST /api/authors - creating new author: {}", dto.name());
        Author created = authorService.createAuthor(dto);
        log.info("Author '{}' created with id {}", created.getName(), created.getId());
        return ResponseEntity
                .created(URI.create("/api/authors/" + created.getId()))
                .body(created);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Author> updateAuthor(@PathVariable Long id, @Valid @RequestBody AuthorDto dto) {
        log.info("PUT /api/authors/{} - updating author: {}", id, dto.name());
        Author updated = authorService.updateAuthor(id, dto);
        log.info("Author with id {} updated successfully", id);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) {
        log.warn("DELETE /api/authors/{} - deleting author", id);
        authorService.deleteAuthor(id);
        log.info("Author with id {} deleted", id);
        return ResponseEntity.noContent().build();
    }

}
