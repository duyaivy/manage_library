package com.quocduy.library.service;

import com.quocduy.library.dto.CreateLoanRequest;
import com.quocduy.library.entity.Book;
import com.quocduy.library.entity.Loan;
import com.quocduy.library.entity.LoanEntity;
import com.quocduy.library.entity.LoanStatus;
import com.quocduy.library.entity.Member;
import com.quocduy.library.exception.LoanAlreadyReturnedException;
import com.quocduy.library.exception.LoanLimitExceededException;
import com.quocduy.library.exception.LoanNotFoundException;
import com.quocduy.library.exception.MemberNotFoundException;
import com.quocduy.library.repository.LoanRepository;
import com.quocduy.library.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LoanService {

    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int DEFAULT_LOAN_DAYS = 14;
    public static final BigDecimal FINE_PER_DAY = BigDecimal.valueOf(5_000L);

    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookService bookService;
    private final MemberService memberService;
    private final Clock clock;

    @Autowired
    public LoanService(
            LoanRepository loanRepository,
            MemberRepository memberRepository,
            BookService bookService,
            MemberService memberService,
            Clock clock
    ) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.bookService = bookService;
        this.memberService = memberService;
        this.clock = clock;
    }

    @Transactional
    public Loan borrowBook(CreateLoanRequest request) {
        // Pessimistic lock on member row serializes concurrent borrows by the same member
        Member member = memberRepository.findByIdForUpdate(request.memberId())
                .orElseThrow(() -> new MemberNotFoundException(request.memberId()));
        Book book = bookService.getById(request.bookId());

        long activeLoans = loanRepository.countActiveLoansByMemberId(member.memberId());
        if (activeLoans >= MAX_ACTIVE_LOANS) {
            throw new LoanLimitExceededException(member.memberId(), MAX_ACTIVE_LOANS);
        }

        synchronized (book) {
            book.borrowOne();
        }

        try {
            LocalDate borrowDate = LocalDate.now(clock);
            LocalDate dueDate = borrowDate.plusDays(DEFAULT_LOAN_DAYS);
            LoanEntity entity = new LoanEntity(
                    book.getBookId(),
                    member.memberId(),
                    borrowDate,
                    dueDate,
                    LoanStatus.BORROWED
            );
            return loanRepository.save(entity).toRecord();
        } catch (RuntimeException ex) {
            synchronized (book) {
                book.returnOne();
            }
            throw ex;
        }
    }

    @Transactional
    public Loan returnBook(int loanId) {
        LoanEntity entity = loanRepository.findEntityByIdForUpdate(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        return switch (entity.getStatus()) {
            case LoanStatus.Returned r -> throw new LoanAlreadyReturnedException(loanId);
            case LoanStatus.Borrowed b -> completeReturn(entity);
            case LoanStatus.Overdue o -> completeReturn(entity);
        };
    }

    private Loan completeReturn(LoanEntity entity) {
        LocalDate returnDate = LocalDate.now(clock);
        BigDecimal fine = calculateFine(entity.getDueDate(), returnDate);

        entity.setReturnDate(returnDate);
        entity.setFineAmount(fine);
        entity.setStatus(LoanStatus.RETURNED);

        Book book = bookService.getById(entity.getBookId());
        synchronized (book) {
            book.returnOne();
        }

        return loanRepository.save(entity).toRecord();
    }

    @Transactional
    public List<Loan> getLoansByMember(int memberId) {
        memberService.getById(memberId);
        LocalDate today = LocalDate.now(clock);

        return loanRepository.findEntitiesByMemberId(memberId).stream()
                .map(entity -> refreshOverdueIfNeeded(entity, today).toRecord())
                .toList();
    }

    private LoanEntity refreshOverdueIfNeeded(LoanEntity entity, LocalDate today) {
        if (entity.getStatus() instanceof LoanStatus.Borrowed && today.isAfter(entity.getDueDate())) {
            entity.setStatus(LoanStatus.OVERDUE);
            entity.setFineAmount(calculateFine(entity.getDueDate(), today));
            return loanRepository.save(entity);
        }
        return entity;
    }

    private BigDecimal calculateFine(LocalDate dueDate, LocalDate asOfDate) {
        if (!asOfDate.isAfter(dueDate)) {
            return BigDecimal.ZERO;
        }
        long overdueDays = ChronoUnit.DAYS.between(dueDate, asOfDate);
        return FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays));
    }
}
