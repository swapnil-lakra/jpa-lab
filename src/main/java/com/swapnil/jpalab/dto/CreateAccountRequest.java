package com.swapnil.jpalab.dto;

public record CreateAccountRequest(
        String holderName,
        String email,
        long initialDepositRupees) {
}
