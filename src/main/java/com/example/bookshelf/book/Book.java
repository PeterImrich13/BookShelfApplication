package com.example.bookshelf.book;

import jakarta.persistence.*;
import com.example.bookshelf.author.*;

@Entity
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String isbn;
    @Column(name = "publish_year")
    private Integer publishYear;
    private Double price;
    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;
    public Book() {}

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getIsbn() {
        return isbn;
    }

    public Integer getPublishYear() {
        return publishYear;
    }

    public Double getPrice() {
        return price;
    }

    public Author getAuthor() {
        return author;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setPublishYear(Integer publishYear) {
        this.publishYear = publishYear;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }
}
