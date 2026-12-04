package com.swapnil.jpalab.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swapnil.jpalab.model.TransactionEntity;

public interface  TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    List<TransactionEntity> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}
