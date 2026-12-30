package com.quocduy.library;

import com.jayway.jsonpath.JsonPath;
import com.quocduy.library.dto.CreateLoanRequest;
import com.quocduy.library.entity.Loan;
import com.quocduy.library.entity.LoanEntity;
import com.quocduy.library.entity.LoanStatus;
import com.quocduy.library.exception.BookUnavailableException;
import com.quocduy.library.exception.LoanLimitExceededException;
import com.quocduy.library.repository.LoanJpaRepository;
import com.quocduy.library.service.LoanService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class LoanControllerTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private LoanJpaRepository loanJpaRepository;

    @Autowired
    private LoanService loanService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private int createMember(String name) throws Exception {
        String response = mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s"}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(response, "$.data.memberId");
    }

    private int borrowBook(int memberId, int bookId) throws Exception {
        String response = mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": %d, "bookId": %d}
                                """.formatted(memberId, bookId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(response, "$.data.loanId");
    }

    @Test
    void shouldBorrowAndReturnBookSuccessfully() throws Exception {
        int memberId = createMember("Nguyễn Minh Khôi");

        String borrowResponse = mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": %d, "bookId": 1}
                                """.formatted(memberId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusCode").value(201))
                .andExpect(jsonPath("$.data.memberId").value(memberId))
                .andExpect(jsonPath("$.data.bookId").value(1))
                .andExpect(jsonPath("$.data.status").value("BORROWED"))
                .andExpect(jsonPath("$.data.fine").value(0))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int loanId = JsonPath.read(borrowResponse, "$.data.loanId");

        mockMvc.perform(get("/loans").param("memberId", String.valueOf(memberId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].loanId").value(loanId))
                .andExpect(jsonPath("$.data[0].status").value("BORROWED"));

        mockMvc.perform(post("/loans/{id}/return", loanId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.data.loanId").value(loanId))
                .andExpect(jsonPath("$.data.status").value("RETURNED"))
                .andExpect(jsonPath("$.data.fine").value(0))
                .andExpect(jsonPath("$.data.returnDate").isNotEmpty());

        mockMvc.perform(post("/loans/{id}/return", loanId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409));
    }

    @Test
    void shouldReturn409WhenBookOutOfStock() throws Exception {
        int member1 = createMember("Thành viên A");
        int member2 = createMember("Thành viên B");

        int loanId = borrowBook(member1, 3);

        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": %d, "bookId": 3}
                                """.formatted(member2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409));

        mockMvc.perform(post("/loans/{id}/return", loanId))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn409WhenMemberExceedsThreeActiveLoans() throws Exception {
        int memberId = createMember("Thành viên mượn nhiều");

        int loan1 = borrowBook(memberId, 2);
        int loan2 = borrowBook(memberId, 2);
        int loan3 = borrowBook(memberId, 2);

        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": %d, "bookId": 2}
                                """.formatted(memberId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409));

        mockMvc.perform(post("/loans/{id}/return", loan1)).andExpect(status().isOk());
        mockMvc.perform(post("/loans/{id}/return", loan2)).andExpect(status().isOk());
        mockMvc.perform(post("/loans/{id}/return", loan3)).andExpect(status().isOk());
    }

    @Test
    void shouldCalculateOverdueStatusAndFineOnGetAndReturn() throws Exception {
        int memberId = createMember("Thành viên quá hạn");
        LocalDate today = LocalDate.now();
        LoanEntity overdueEntity = new LoanEntity(
                2,
                memberId,
                today.minusDays(20),
                today.minusDays(6),
                LoanStatus.BORROWED
        );
        int loanId = loanJpaRepository.save(overdueEntity).getLoanId();

        mockMvc.perform(get("/loans").param("memberId", String.valueOf(memberId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].loanId").value(loanId))
                .andExpect(jsonPath("$.data[0].status").value("OVERDUE"))
                .andExpect(jsonPath("$.data[0].fine").value(30000));

        mockMvc.perform(post("/loans/{id}/return", loanId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.loanId").value(loanId))
                .andExpect(jsonPath("$.data.status").value("RETURNED"))
                .andExpect(jsonPath("$.data.fine").value(30000));
    }

    @Test
    void shouldReturn400WhenBorrowRequestInvalid() throws Exception {
        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": 0, "bookId": null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));
    }

    @Test
    void shouldReturn404WhenMemberOrBookOrLoanNotFound() throws Exception {
        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": 99999, "bookId": 1}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));

        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": 1, "bookId": 99999}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));

        mockMvc.perform(post("/loans/99999/return"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));

        mockMvc.perform(get("/loans").param("memberId", "99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404));
    }

    @Test
    void shouldReturn400WhenGetLoansMissingMemberId() throws Exception {
        mockMvc.perform(get("/loans"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));
    }

    @Test
    void shouldEnforceBorrowLimitUnderConcurrentRequests() throws Exception {
        int memberId = createMember("Thành viên concurrent");
        int threads = 20;
        CountDownLatch startGate = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger limitExceededCount = new AtomicInteger();
        List<Loan> createdLoans = java.util.Collections.synchronizedList(new ArrayList<>());

        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    try {
                        Loan loan = loanService.borrowBook(new CreateLoanRequest(memberId, 2));
                        createdLoans.add(loan);
                        successCount.incrementAndGet();
                    } catch (LoanLimitExceededException ex) {
                        limitExceededCount.incrementAndGet();
                    }
                    return null;
                }));
            }
            startGate.countDown();
            for (Future<?> future : futures) {
                future.get();
            }
        } finally {
            for (Loan loan : createdLoans) {
                loanService.returnBook(loan.loanId());
            }
        }

        assertEquals(3, successCount.get());
        assertEquals(threads - 3, limitExceededCount.get());
    }

    @Test
    void shouldPreventOverBorrowingLastCopyUnderConcurrentRequests() throws Exception {
        int threads = 20;
        List<Integer> memberIds = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            memberIds.add(createMember("Reader " + i));
        }

        CountDownLatch startGate = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger unavailableCount = new AtomicInteger();
        List<Loan> createdLoans = java.util.Collections.synchronizedList(new ArrayList<>());

        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            List<Future<?>> futures = new ArrayList<>();
            for (int memberId : memberIds) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    try {
                        Loan loan = loanService.borrowBook(new CreateLoanRequest(memberId, 3));
                        createdLoans.add(loan);
                        successCount.incrementAndGet();
                    } catch (BookUnavailableException ex) {
                        unavailableCount.incrementAndGet();
                    }
                    return null;
                }));
            }
            startGate.countDown();
            for (Future<?> future : futures) {
                future.get();
            }
        } finally {
            for (Loan loan : createdLoans) {
                loanService.returnBook(loan.loanId());
            }
        }

        assertEquals(1, successCount.get());
        assertEquals(threads - 1, unavailableCount.get());
    }
}
