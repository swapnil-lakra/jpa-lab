package com.swapnil.jpalab.dto;

import java.util.List;

public record AccountTransactionsSummaryResponse(
        Long accountId,
        String holderName,
        long balanceRupees,
        int transactionCount,
        List<TransactionResponse> transactions) {
}