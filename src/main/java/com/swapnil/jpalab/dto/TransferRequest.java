package com.swapnil.jpalab.dto;

public record TransferRequest(
        Long fromAccountId,
        Long toAccountId,
        long amountRupees,
        String description) {
}
