package com.example.bookshelf.book;

import com.example.bookshelf.author.Author;
import com.example.bookshelf.author.AuthorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.aggregator.AggregateWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scripting.bsh.BshScriptEvaluator;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllBooks() {
        Book b1 = new Book();
        b1.setTitle("Book One");
        Book b2 = new Book();
        b2.setTitle("Book Two");

        Page<Book> page = new PageImpl<>(List.of(b1, b2));

        when(bookRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<Book> result = bookService.getAllBooks(PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        verify(bookRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void testGetBookById_Found() {
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Harry Potter");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Book result = bookService.getBookById(1L);

        assertThat(result.getTitle()).isEqualTo("Harry Potter");
    }

    @Test
    void testGetBookById_NotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> bookService.getBookById(99L));
    }

    @Test
    void testCreateBook() {
        Author author = new Author();
        author.setId(1L);
        author.setName("J.K. Rowling");

        BookDto dto = new BookDto("Harry Potter", "1234567890123", 1993, 13.13, 1L);

        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenAnswer(i -> {
            Book b = i.getArgument(0);
            b.setId(10L);
            return b;
        });

        Book result = bookService.createBook(dto);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getAuthor().getName()).isEqualTo("J.K. Rowling");
        assertThat(result.getTitle()).isEqualTo("Harry Potter");

        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void testUpdateBook() {
        Author author = new Author();
        author.setId(1L);
        author.setName("J.K. Rowling");

        Book existing = new Book();
        existing.setId(5L);
        existing.setTitle("Harry Potter");

        BookDto dto = new BookDto("Harry Potter and the prisoner of Azkaban", "9876543210123", 1995, 20.25, 1L);

        when(bookRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        when(bookRepository.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

        Book result = bookService.updateBook(5L, dto);

        assertThat(result.getTitle()).isEqualTo("Harry Potter and the prisoner of Azkaban");
        assertThat(result.getAuthor().getName()).isEqualTo("J.K. Rowling");
    }
    @Test
    void testDeleteBook() {
        doNothing().when(bookRepository).deleteById(1L);

        bookService.deleteBook(1L);

        verify(bookRepository, times(1)).deleteById(1L);


        }
    }






