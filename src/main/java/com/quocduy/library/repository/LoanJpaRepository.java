package com.quocduy.library.repository;

import com.quocduy.library.entity.LoanEntity;
import com.quocduy.library.entity.LoanStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoanJpaRepository extends JpaRepository<LoanEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM LoanEntity l WHERE l.loanId = :id")
    Optional<LoanEntity> findByIdForUpdate(@Param("id") int id);

    long countByMemberIdAndStatusNot(int memberId, LoanStatus status);

    List<LoanEntity> findAllByMemberIdOrderByLoanIdAsc(int memberId);
}
