package com.quocduy.library.repository;

import com.quocduy.library.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberJpaRepository extends JpaRepository<MemberEntity, Integer> {
    List<MemberEntity> findAllByOrderByMemberIdAsc();
}
