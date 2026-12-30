package com.quocduy.library.repository;

import com.quocduy.library.entity.MemberEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberJpaRepository extends JpaRepository<MemberEntity, Integer> {
    List<MemberEntity> findAllByOrderByMemberIdAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM MemberEntity m WHERE m.memberId = :id")
    Optional<MemberEntity> findByIdForUpdate(@Param("id") int id);
}
