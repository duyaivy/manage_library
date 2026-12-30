package com.quocduy.library.repository;

import com.quocduy.library.entity.Member;
import com.quocduy.library.entity.MemberEntity;
import com.quocduy.library.exception.MemberNotFoundException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MemberRepository implements com.quocduy.library.repository.Repository<Member, Integer> {

    private final MemberJpaRepository jpaRepository;

    public MemberRepository(MemberJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void add(Member item) {
        jpaRepository.save(new MemberEntity(item.name()));
    }

    public Member create(String name) {
        return jpaRepository.save(new MemberEntity(name)).toRecord();
    }

    @Override
    public Optional<Member> findById(Integer id) {
        return jpaRepository.findById(id).map(MemberEntity::toRecord);
    }

    public Optional<Member> findByIdForUpdate(int id) {
        return jpaRepository.findByIdForUpdate(id).map(MemberEntity::toRecord);
    }

    @Override
    public List<Member> getAll() {
        return jpaRepository.findAllByOrderByMemberIdAsc().stream()
                .map(MemberEntity::toRecord)
                .toList();
    }

    public Member update(Member item) {
        MemberEntity entity = jpaRepository.findById(item.memberId())
                .orElseThrow(() -> new MemberNotFoundException(item.memberId()));
        entity.setName(item.name());
        return jpaRepository.save(entity).toRecord();
    }

    @Override
    public void remove(Member item) {
        jpaRepository.deleteById(item.memberId());
    }
}
