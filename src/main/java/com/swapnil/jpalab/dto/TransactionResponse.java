package com.swapnil.jpalab.dto;

import java.time.Instant;

import com.swapnil.jpalab.model.TransactionEntity;
import com.swapnil.jpalab.model.TransactionType;

public record TransactionResponse(Long id,
        Long accountId,
        TransactionType type,
        long amountRupees,
        long amountPaise,
        String description,
        Instant createdAt) {
    public static TransactionResponse fromEntity(TransactionEntity tx){
        return new TransactionResponse(
            tx.getId(), 
            tx.getAccount() != null ? tx.getAccount().getId() : null,
            tx.getType(),
            tx.getAmountPaise() / 100L,
            tx.getAmountPaise(),
            tx.getDescription(),
            tx.getCreatedAt());
    }
}
