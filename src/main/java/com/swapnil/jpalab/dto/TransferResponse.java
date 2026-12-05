package com.swapnil.jpalab.dto;

public record TransferResponse(
        Long fromAccountId,
        Long toAccountId,
        long amountRupees,
        long amountPaise,
        long fromAccountNewBalanceRupees,
        long toAccountNewBalanceRupees,
        String description) {
}
