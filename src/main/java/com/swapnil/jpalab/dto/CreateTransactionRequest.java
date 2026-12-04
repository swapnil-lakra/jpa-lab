package com.swapnil.jpalab.dto;

import com.swapnil.jpalab.model.TransactionType;

public record CreateTransactionRequest (
    TransactionType type,
    long amountRupees,
    String description 
){}
