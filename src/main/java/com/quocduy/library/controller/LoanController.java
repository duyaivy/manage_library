package com.quocduy.library.controller;

import com.quocduy.library.dto.ApiResponse;
import com.quocduy.library.dto.CreateLoanRequest;
import com.quocduy.library.entity.Loan;
import com.quocduy.library.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Loan> borrowBook(@Valid @RequestBody CreateLoanRequest request) {
        return ApiResponse.success(HttpStatus.CREATED.value(), loanService.borrowBook(request));
    }

    @PostMapping("/{id}/return")
    public ApiResponse<Loan> returnBook(@PathVariable int id) {
        return ApiResponse.success(HttpStatus.OK.value(), loanService.returnBook(id));
    }

    @GetMapping
    public ApiResponse<List<Loan>> getLoansByMember(@RequestParam int memberId) {
        return ApiResponse.success(HttpStatus.OK.value(), loanService.getLoansByMember(memberId));
    }
}
