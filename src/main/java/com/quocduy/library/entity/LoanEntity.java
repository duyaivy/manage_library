package com.quocduy.library.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
public class LoanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loan_id")
    private Integer loanId;

    @Column(name = "book_id", nullable = false)
    private Integer bookId;

    @Column(name = "member_id", nullable = false)
    private Integer memberId;

    @Column(name = "borrow_date", nullable = false)
    private LocalDate borrowDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Convert(converter = LoanStatusConverter.class)
    @Column(name = "status", nullable = false, length = 20)
    private LoanStatus status;

    @Column(name = "fine_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal fineAmount = BigDecimal.ZERO;

    public LoanEntity(int bookId, int memberId, LocalDate borrowDate, LocalDate dueDate, LoanStatus status) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = status;
        this.fineAmount = BigDecimal.ZERO;
    }

    public Loan toRecord() {
        return new Loan(
                loanId != null ? loanId : 0,
                bookId != null ? bookId : 0,
                memberId != null ? memberId : 0,
                borrowDate,
                dueDate,
                returnDate,
                status,
                fineAmount
        );
    }
}
