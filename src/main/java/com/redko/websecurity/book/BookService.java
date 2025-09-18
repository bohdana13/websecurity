package com.redko.websecurity.book;

/*
@author   User
@project   websecurity
@class  BookService
@version  1.0.0
@since 18.09.2025 - 19.14
*/


import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class BookService {

    private final BookRepository repository;

    private List<Book> books;

    @PostConstruct
    void init() {
        books.add(new Book("1", "name1", "description"));
        books.add(new Book("2", "name2", "description2"));
        books.add(new Book("3", "name3", "description3"));
        repository.saveAll(books);
    }

    public List<Book> getAll() {
        return repository.findAll();
    }

    public Book getById(String id) {
        return repository.findById(id).orElse(null);
    }

    public void deleteById(String id) {
        repository.deleteById(id);
    }

    public Book create(Book books) {
        return repository.save(books);
    }

    public Book update(Book books) {
        return repository.save(books);
    }
}