package com.quocduy.library.exception;

public class BookUnavailableException extends RuntimeException {
    public BookUnavailableException(String title) {
        super("Sách đã hết: " + title);
    }
}