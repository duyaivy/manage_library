package com.quocduy.library.exception;

public class LoanAlreadyReturnedException extends RuntimeException {
    public LoanAlreadyReturnedException(int id) {
        super("Phiếu mượn đã được trả trước đó: " + id);
    }
}
