package com.quocduy.library.exception;

public class LoanNotFoundException extends RuntimeException {
    public LoanNotFoundException(int id) {
        super("Không tìm thấy phiếu mượn với id: " + id);
    }
}
