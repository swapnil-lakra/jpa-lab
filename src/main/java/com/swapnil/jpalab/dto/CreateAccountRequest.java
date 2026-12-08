package com.swapnil.jpalab.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
        @NotBlank(message = "Holder name must not be blank") 
        String holderName,

        @NotBlank(message = "Email must not be blank")
        @Email(message = "Email must be valid")
        String email,

        @NotNull(message = "Initial deposit is required")
        @Min(value = 0, message = "Initial deposit cannot be negative")
        long initialDepositRupees) {
}
