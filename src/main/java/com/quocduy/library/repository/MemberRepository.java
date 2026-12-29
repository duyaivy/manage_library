package com.quocduy.library.repository;

import com.quocduy.library.entity.Member;

import java.util.List;
import java.util.Optional;

public class MemberRepository implements com.quocduy.library.repository.Repository<Member, Integer>{
    @Override
    public void add(Member item) {

    }

    @Override
    public Optional<Member> findById(Integer integer) {
        return Optional.empty();
    }

    @Override
    public List<Member> getAll() {
        return List.of();
    }

    @Override
    public void remove(Member item) {

    }
}
