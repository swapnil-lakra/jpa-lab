package com.swapnil.jpalab.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity 
@Table(name = "accounts")
public class AccountEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "holder_name", nullable = false, length = 120) 
    private String holderName;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(name = "balance_paise", nullable = false)
    private Long balancePaise;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "account", fetch = FetchType.LAZY, cascade = CascadeType.PERSIST) 
    private List<TransactionEntity> transactions = new ArrayList<>();

    protected AccountEntity(){
        // Required by JPA
    }

    public AccountEntity(
            String holderName,
            String email,
            long balancePaise,
            boolean active,
            Instant createdAt) {
        this.holderName = holderName;
        this.email = email;
        this.balancePaise = balancePaise;
        this.active = active;
        this.createdAt = createdAt;
    }

    public void addTransaction(TransactionEntity tx){
        if(tx == null){
            return;
        }
        transactions.add(tx);
        if(tx.getAccount() != this){
            tx.setAccount(this);
        }
    }

    public void removeTransactions(TransactionEntity tx){
        transactions.remove(tx);
        tx.setAccount(null);
    }

    public Long getId(){
        return id;
    }

    public String getHolderName(){
        return holderName;
    }

    public void setHolderName(String holdername){
        this.holderName = holdername;
    }

    public String getEmail(){
        return email;
    }

    public void setEmail(String email){
        this.email = email;
    }

    public long getBalancePaise(){
        return balancePaise;
    }

    public void setBalancePaise(long balancePaise){
        this.balancePaise = balancePaise;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public List<TransactionEntity> getTransactions(){
        return Collections.unmodifiableList(transactions);
    }
    
}
