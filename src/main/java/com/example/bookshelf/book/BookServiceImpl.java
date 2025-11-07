package com.example.bookshelf.book;

import com.example.bookshelf.author.Author;
import com.example.bookshelf.author.AuthorRepository;
import java.util.*;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
class BookServiceImpl implements BookService {

    public final BookRepository bookRepository;
    public final AuthorRepository authorRepository;

    public BookServiceImpl(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Override
    public Page<Book> getAllBooks(Pageable pageable) {
        log.info("Fetching all books from database (page: {}, size: {})",
        pageable.getPageNumber(), pageable.getPageSize());
        Page<Book> books = bookRepository.findAll(pageable);
        log.debug("Fetched {} books on current page, total {} books in database",
                books.getNumberOfElements(), books.getTotalElements());
        return books;
    }

    @Override
    public Book getBookById(Long id) {
        log.info("Fetching book with id {}", id);
        return bookRepository.findById(id)
                .map(book -> { log.debug("Found book: {}", book.getTitle());
                return book;
                })
                .orElseThrow(() -> {
                    log.error("Book with id {} not found", id);
                    return new RuntimeException("Book not found");
                });
    }
    @Override
    public Book createBook(BookDto dto) {
        log.info("Creating new book: {}", dto.title());
        Author author = authorRepository.findById(dto.authorId())
                .orElseThrow(() -> {log.error("Author with id {} not found while creating book '{}'", dto.authorId(), dto.title());
                return new RuntimeException("Author not found");
                });

        Book book = new Book();
        book.setTitle(dto.title());
        book.setIsbn(dto.isbn());
        book.setPublishYear(dto.publishYear());
        book.setPrice((dto.price()));
        book.setAuthor(author);
        Book saved = bookRepository.save(book);
        log.debug("Book '{}' created successfully with id {}", saved.getTitle(), saved.getId());
        return saved;
    }
    @Override
    public Book updateBook(Long id, BookDto dto) {
        log.info("Updating book with id: {}", id);
        Book book = getBookById(id);
        Author author = authorRepository.findById(dto.authorId())
                .orElseThrow(() -> {log.error("Author with id {} not found while updating book '{}'", dto.authorId(), dto.title());
                return new RuntimeException("Author not found");
                });

        book.setTitle(dto.title());
        book.setIsbn(dto.isbn());
        book.setPublishYear(dto.publishYear());
        book.setPrice(dto.price());
        book.setAuthor(author);
        Book updated = bookRepository.save(book);
        log.debug("Book '{}' updated successfully with id {}", updated.getTitle(), updated.getId());
        return updated;


    }
    @Override
    public void deleteBook(Long id) {
        log.warn("Deleting book with id: {}", id);
        bookRepository.deleteById(id);
        log.info("Book with id {} deleted", id);
    }
}
