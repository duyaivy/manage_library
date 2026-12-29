package com.quocduy.library.exception;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(int id) {
        super(("Không tìm thấy sách có id: " + id));
    }
}
