package com.swapnil.jpalab.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "accounts")
public class AccountEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "holder_name", nullable = false, length = 120) 
    private String holderName;

    @Column(name = "email", nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "balance_paise", nullable = false)
    private Long balancePaise;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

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
    
}
