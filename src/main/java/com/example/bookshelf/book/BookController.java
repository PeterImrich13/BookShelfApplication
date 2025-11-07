package com.example.bookshelf.book;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping("/api/books")
public class BookController {
    public final BookService bookService;
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<Page<Book>> getAllBooks(Pageable pageable) {
        log.info("GET /api/books - fetching books(page: {}, size: {}, sort: {})",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());
        Page<Book> books = bookService.getAllBooks(pageable);
        log.info("Fetched {} books on Page {}, total {} books in database",
                books.getNumberOfElements(), books.getNumber() +1, books.getTotalElements());
        return ResponseEntity.ok(books);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        log.info("GET /api/books/{} - fetching book details", id);
        Book book = bookService.getBookById(id);
        log.info("Fetched book with id {}", id);
        return ResponseEntity.ok(book);
    }
    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody BookDto dto) {
        log.info("POST /api/books - creating new book: {}", dto.title());
        Book created = bookService.createBook(dto);
        log.info("Book '{}' created with id {}", created.getTitle(), created.getId());
        return ResponseEntity.created(URI.create("/api/books/" + created.getId())).body(created);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @Valid @RequestBody BookDto dto) {
        log.info("PUT /api/books/{} - updating book: {}", id, dto.title());
        Book updated = bookService.updateBook(id, dto);
        log.info("Book '{}' updated with id: {}", updated.getTitle(), updated.getId());
        return ResponseEntity.ok(updated);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        log.warn("DELETE /api/books/{} - deleting book", id);
        bookService.deleteBook(id);
        log.info("Book with id {} deleted", id);
        return ResponseEntity.noContent().build();
    }
}
