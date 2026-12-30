package com.quocduy.library.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Loan(
        int loanId,
        int bookId,
        int memberId,
        LocalDate borrowDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status,
        BigDecimal fine
) {
}
