package com.redko.websecurity.book;

/*
@author   User
@project   websecurity
@class  BookRestController
@version  1.0.0
@since 18.09.2025 - 19.13
*/


import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/books")
@AllArgsConstructor
public class BookRestController {

    private final BookService service;

    @GetMapping
    public List<Book> getBooks() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Book getOneBook(@PathVariable String id) {
        return service.getById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.deleteById(id);
    }

    @PostMapping
    public Book create(@RequestBody Book book) {
        return service.create(book);
    }

    @PutMapping
    public Book update(@RequestBody Book book) {
        return service.update(book);
    }

    @GetMapping("/hello/user")
    public String helloUser() {
        return "Hello User!";
    }

    @GetMapping("hello/admin")
    public String helloAdmin() {
        return "Hello Admin!";
    }

    @GetMapping("hello/unknown")
    public String helloUnknown() {
        return "Hello Unknown!";
    }

    @GetMapping("hello/superadmin")
    public String helloSuperadmin() {
        return "Hello superadmin!";
    }

    @GetMapping("hello/shared")
    public String helloshared() {
        return "Hello Admin or User!";
    }

}
