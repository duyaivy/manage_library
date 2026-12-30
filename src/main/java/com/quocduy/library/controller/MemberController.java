package com.quocduy.library.controller;

import com.quocduy.library.dto.ApiResponse;
import com.quocduy.library.dto.CreateMemberRequest;
import com.quocduy.library.entity.Member;
import com.quocduy.library.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Member> createMember(@Valid @RequestBody CreateMemberRequest request) {
        return ApiResponse.success(HttpStatus.CREATED.value(), memberService.create(request));
    }

    @GetMapping
    public ApiResponse<List<Member>> getAllMembers() {
        return ApiResponse.success(HttpStatus.OK.value(), memberService.getAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Member> getMemberById(@PathVariable int id) {
        return ApiResponse.success(HttpStatus.OK.value(), memberService.getById(id));
    }
}
