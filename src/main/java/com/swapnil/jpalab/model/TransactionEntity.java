package com.swapnil.jpalab.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name = "transactions") 
public class TransactionEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TransactionType type;

    @Column(name = "amount_paise", nullable = false)
    private long amountPaise;
    
    @Column(nullable = false, length = 160)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected TransactionEntity(){}

    public TransactionEntity(
            TransactionType type,
            long amountPaise,
            String description,
            Instant createdAt) {
        this.type = type;
        this.amountPaise = amountPaise;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId(){
        return id;
    }

    public AccountEntity getAccount(){
        return account;
    }

    public void setAccount(AccountEntity account){
        this.account = account;
    }

    public TransactionType getType(){
        return type;
    }

    public long getAmountPaise(){
        return amountPaise;
    }

    public String getDescription(){
        return description;
    }

    public Instant getCreatedAt(){
        return createdAt;
    }
}
