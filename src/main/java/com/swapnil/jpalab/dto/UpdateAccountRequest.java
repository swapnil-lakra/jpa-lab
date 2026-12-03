package com.swapnil.jpalab.dto;

public record UpdateAccountRequest(
        String holderName,
        String email,
        long balanceRupees,
        boolean active) {
}
