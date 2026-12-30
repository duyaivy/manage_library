package com.quocduy.library.service;

import com.quocduy.library.dto.CreateMemberRequest;
import com.quocduy.library.entity.Member;
import com.quocduy.library.exception.MemberNotFoundException;
import com.quocduy.library.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    public Member create(CreateMemberRequest request) {
        return repository.create(request.name().trim());
    }

    public List<Member> getAll() {
        return repository.getAll();
    }

    public Member getById(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }
}
