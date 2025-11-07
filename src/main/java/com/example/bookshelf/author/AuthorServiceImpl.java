package com.example.bookshelf.author;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
class AuthorServiceImpl implements AuthorService {
    public final AuthorRepository authorRepository;

    public AuthorServiceImpl(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    @Override
    public List<Author> getAllAuthors() {
        log.info("Fetching all authors from database");
        List<Author> authors = authorRepository.findAll();
        log.debug("Fetched {} authors", authors.size());
        return authors;
    }

    @Override
    public Author getAuthorById(Long id) {
        log.info("Fetching author with id {}", id);
        return authorRepository.findById(id)
                .map(author -> { log.debug("Found author: {}", author.getName());
        return author;
                })
                .orElseThrow(() -> {
                    log.error("Author with id {} not found", id);
                    return new RuntimeException("Author not found");
                });
    }

    @Override
    public Author createAuthor(AuthorDto dto) {
        log.info("Creating new author: {}", dto.name());
        Author author = new Author();
        author.setName(dto.name());
        author.setEmail(dto.email());
        author.setBirthYear(dto.birthYear());

        Author saved = authorRepository.save(author);
        log.debug("Author created with id {}", saved.getId());
        return saved;
    }
    @Override
    public Author updateAuthor(Long id, AuthorDto dto) {
        log.info("Updating author with id {}", id);
        Author author = getAuthorById(id);
        author.setName(dto.name());
        author.setEmail(dto.email());
        author.setBirthYear(dto.birthYear());

        Author updated = authorRepository.save(author);
        log.debug("Author with id {} updated successfully", updated.getId());
        return updated;
    }

    @Override
    public void deleteAuthor(Long id) {
        log.warn("Deleting author with id {}", id);
        authorRepository.deleteById(id);
        log.info("Author with id {} deleted", id);
    }
}
