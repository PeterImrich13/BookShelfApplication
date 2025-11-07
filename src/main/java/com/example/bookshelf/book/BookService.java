package com.example.bookshelf.book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;



interface BookService {

    Page<Book> getAllBooks(Pageable pageable);
    Book getBookById(Long id);
    Book createBook(BookDto dto);
    Book updateBook(Long id, BookDto dto);
    void deleteBook(Long id);
}

