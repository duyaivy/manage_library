package com.quocduy.library.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateLoanRequest(
        @NotNull(message = "memberId không được để trống")
        @Positive(message = "memberId phải là số dương")
        Integer memberId,

        @NotNull(message = "bookId không được để trống")
        @Positive(message = "bookId phải là số dương")
        Integer bookId
) {
}
