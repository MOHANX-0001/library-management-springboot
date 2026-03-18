package com.library.exception;

public class BookAlreadyIssuedException extends RuntimeException {
    public BookAlreadyIssuedException(String title) {
        super("Book '" + title + "' is already issued.");
    }
}
