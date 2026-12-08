package com.swapnil.jpalab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TransferRequest(
        @NotNull(message = "fromAccountId is required")
        @Positive(message = "fromAccountId must be positive")
        Long fromAccountId,

        @NotNull(message = "toAccountId is required")
        @Positive(message = "toAccountId must be positive")
        Long toAccountId,

        @NotNull(message = "amountRupees is required")
        @Positive(message = "amountRupees must be greater than 0")
        long amountRupees,

        @NotBlank(message = "description must not be blank")
        String description) {
}
