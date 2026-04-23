package com.morganmckinley.bookstore.controller;

import com.morganmckinley.bookstore.api.BooksApi;
import com.morganmckinley.bookstore.model.Book;
import com.morganmckinley.bookstore.model.BookInput;
import com.morganmckinley.bookstore.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BookController implements BooksApi {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Override
    public ResponseEntity<List<Book>> searchBooks(String title, String author) {
        return ResponseEntity.ok(bookService.search(title, author));
    }

    @Override
    public ResponseEntity<Book> getBookByIsbn(String isbn) {
        return ResponseEntity.ok(bookService.findByIsbn(isbn));
    }

    @Override
    public ResponseEntity<Book> addBook(BookInput bookInput) {
        Book created = bookService.create(bookInput);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<Book> updateBook(String isbn, BookInput bookInput) {
        return ResponseEntity.ok(bookService.update(isbn, bookInput));
    }

    @Override
    public ResponseEntity<Void> deleteBook(String isbn) {
        bookService.delete(isbn);
        return ResponseEntity.noContent().build();
    }
}
