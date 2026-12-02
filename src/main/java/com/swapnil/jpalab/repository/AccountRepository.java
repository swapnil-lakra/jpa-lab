package com.swapnil.jpalab.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.swapnil.jpalab.model.AccountEntity;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    
}
