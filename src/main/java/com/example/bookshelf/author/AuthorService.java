package com.example.bookshelf.author;

import java.util.*;
public interface AuthorService {
    List<Author> getAllAuthors();
    Author getAuthorById(Long id);
    Author createAuthor(AuthorDto dto);
    Author updateAuthor(Long id, AuthorDto dto);
    void deleteAuthor(Long id);
}

