package com.quocduy.library.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Sealed hierarchy representing the lifecycle state of a book loan.
 */
public sealed interface LoanStatus permits LoanStatus.Borrowed, LoanStatus.Returned, LoanStatus.Overdue {

    LoanStatus BORROWED = new Borrowed();
    LoanStatus RETURNED = new Returned();
    LoanStatus OVERDUE = new Overdue();

    record Borrowed() implements LoanStatus {
    }

    record Returned() implements LoanStatus {
    }

    record Overdue() implements LoanStatus {
    }

    @JsonValue
    default String code() {
        return switch (this) {
            case Borrowed b -> "BORROWED";
            case Returned r -> "RETURNED";
            case Overdue o -> "OVERDUE";
        };
    }

    @JsonCreator
    static LoanStatus fromCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Trạng thái phiếu mượn không được để trống");
        }
        return switch (code.trim().toUpperCase(Locale.ROOT)) {
            case "BORROWED" -> BORROWED;
            case "RETURNED" -> RETURNED;
            case "OVERDUE" -> OVERDUE;
            default -> throw new IllegalArgumentException("Trạng thái phiếu mượn không hợp lệ: " + code);
        };
    }
}
