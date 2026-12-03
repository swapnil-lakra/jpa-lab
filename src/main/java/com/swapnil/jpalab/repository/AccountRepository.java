package com.swapnil.jpalab.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swapnil.jpalab.model.AccountEntity;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    Optional<AccountEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<AccountEntity> findByActiveTrueAndBalancePaiseGreaterThanEqualOrderByBalancePaiseDesc(long minBalancePaise);

    List<AccountEntity> findByHolderNameContainingIgnoreCase(String holderName);
}
