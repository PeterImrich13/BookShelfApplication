package com.example.bookshelf.author;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class AuthorServiceImplTest {

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private AuthorServiceImpl authorService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllAuthors() {
        Author a1 = new Author();
        a1.setName("Author One");
        Author a2 = new Author();
        a2.setName("Author Two");

        when(authorRepository.findAll()).thenReturn(Arrays.asList(a1, a2));

        List<Author> result = authorService.getAllAuthors();

        assertThat(result).hasSize(2);
        verify(authorRepository, times(1)).findAll();
    }
    @Test
    void testGetAuthorById_Found() {
        Author author = new Author();
        author.setId(1L);
        author.setName("George Orwell");

        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        Author result = authorService.getAuthorById(1L);

        assertThat(result.getName()).isEqualTo("George Orwell");
    }
    @Test
    void testGetAuthorById_NotFound() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authorService.getAuthorById(99L));
    }
    @Test
    void testCreateAuthor() {
        AuthorDto dto = new AuthorDto("George Orwell", "orwellhasnoemail@example.com", 1903);

        Author saved = new Author();
        saved.setId(1L);
        saved.setName(dto.name());
        saved.setEmail(dto.email());
        saved.setBirthYear(dto.birthYear());

        when(authorRepository.save(any(Author.class))).thenReturn(saved);

        Author result = authorService.createAuthor(dto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("orwellhasnoemail@example.com");
        verify(authorRepository, times(1)).save(any(Author.class));
    }
    @Test
    void testUpdateAuthor() {
        Author existing = new Author();
        existing.setId(1L);
        existing.setName("Old Name");

        when(authorRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(authorRepository.save(any(Author.class))).thenAnswer(i -> i.getArgument(0));

        AuthorDto dto = new AuthorDto("New Name", "new@example.com", 1950);

        Author result = authorService.updateAuthor(1L, dto);

        assertThat(result.getName()).isEqualTo("New Name");
        assertThat(result.getEmail()).isEqualTo("new@example.com");
        verify(authorRepository, times(1)).save(existing);
    }
    @Test
    void testDeleteAuthor() {
        doNothing().when(authorRepository).deleteById(1L);

        authorService.deleteAuthor(1L);

        verify(authorRepository, times(1)).deleteById(1L);
    }
}
