package com.quocduy.library.exception;

public class MemberNotFoundException extends RuntimeException {
    public MemberNotFoundException(int id) {
        super("Không tìm thấy thành viên có id: " + id);
    }
}
