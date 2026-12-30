package com.quocduy.library.repository;

import com.quocduy.library.entity.Loan;
import com.quocduy.library.entity.LoanEntity;
import com.quocduy.library.entity.LoanStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class LoanRepository implements com.quocduy.library.repository.Repository<Loan, Integer> {

    private final LoanJpaRepository jpaRepository;

    public LoanRepository(LoanJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void add(Loan item) {
        jpaRepository.save(new LoanEntity(
                item.bookId(),
                item.memberId(),
                item.borrowDate(),
                item.dueDate(),
                item.status()
        ));
    }

    public LoanEntity save(LoanEntity entity) {
        return jpaRepository.save(entity);
    }

    public Optional<LoanEntity> findEntityById(Integer id) {
        return jpaRepository.findById(id);
    }

    public Optional<LoanEntity> findEntityByIdForUpdate(int id) {
        return jpaRepository.findByIdForUpdate(id);
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        return jpaRepository.findById(id).map(LoanEntity::toRecord);
    }

    @Override
    public List<Loan> getAll() {
        return jpaRepository.findAll().stream()
                .map(LoanEntity::toRecord)
                .toList();
    }

    public long countActiveLoansByMemberId(int memberId) {
        return jpaRepository.countByMemberIdAndStatusNot(memberId, LoanStatus.RETURNED);
    }

    public List<LoanEntity> findEntitiesByMemberId(int memberId) {
        return jpaRepository.findAllByMemberIdOrderByLoanIdAsc(memberId);
    }

    @Override
    public void remove(Loan item) {
        jpaRepository.deleteById(item.loanId());
    }
}
