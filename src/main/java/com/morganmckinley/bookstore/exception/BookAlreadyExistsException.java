package com.morganmckinley.bookstore.exception;

public class BookAlreadyExistsException extends RuntimeException {
    public BookAlreadyExistsException(String isbn) {
        super("Book with ISBN '" + isbn + "' already exists");
    }
}
