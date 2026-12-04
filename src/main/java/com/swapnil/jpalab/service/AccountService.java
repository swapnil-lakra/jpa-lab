package com.swapnil.jpalab.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.swapnil.jpalab.dto.AccountResponse;
import com.swapnil.jpalab.dto.CreateAccountRequest;
import com.swapnil.jpalab.dto.UpdateAccountRequest;
import com.swapnil.jpalab.model.AccountEntity;
import com.swapnil.jpalab.repository.AccountRepository;

@Service 
public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    public AccountResponse createAccount(CreateAccountRequest request){
        String normalizedEmail = request.email().trim().toLowerCase();
        if(accountRepository.existsByEmailIgnoreCase(normalizedEmail)){
            throw new IllegalArgumentException("Account already exists for email: " + normalizedEmail);
        }

        long initialPaise = Math.max(0L, request.initialDepositRupees()) * 100L;
        AccountEntity entity = new AccountEntity(
            request.holderName().trim(), 
            request.email().trim().toLowerCase(),
            initialPaise,
            true,
            Instant.now());
        
        AccountEntity saved = accountRepository.save(entity);
        return AccountResponse.fromEntity(saved);
    }

    public List<AccountResponse> getAllAccounts(){
        return accountRepository.findAll().stream()
               .map(AccountResponse::fromEntity)
               .toList();
    }

    public Optional<AccountResponse> getAccountById(Long id){
        return accountRepository.findById(id)
               .map(AccountResponse::fromEntity);
    }

    public Optional<AccountResponse> findByEmail(String email){
        return accountRepository.findByEmailIgnoreCase(email.trim())
               .map(AccountResponse::fromEntity);
    }

    public List<AccountResponse> findHighBalanceActiveAccounts(long minBalanceRupees){
        long minPaise = Math.max(0L, minBalanceRupees) * 100L;
        return accountRepository
               .findByActiveTrueAndBalancePaiseGreaterThanEqualOrderByBalancePaiseDesc(minPaise)
               .stream()
               .map(AccountResponse::fromEntity)
               .toList();
    }

    public List<AccountResponse> searchByHolderName(String query){
        return accountRepository.findByHolderNameContainingIgnoreCase(query.trim()).stream()
               .map(AccountResponse::fromEntity)
               .toList();
    }

    public List<AccountResponse> filterAccounts(Boolean active, Long minBalanceRupees){
        Long minPaise = minBalanceRupees == null ? null : Math.max(0L, minBalanceRupees) * 100L;
        return accountRepository.searchAccounts(active, minPaise).stream()
                .map(AccountResponse::fromEntity)
                .toList();
    }

    public long getTotalBalanceRupeesByStatus(boolean active){
        long totalPaise = accountRepository.sumBalancePaiseByActiveNative(active);
        return totalPaise / 100L;
    }

    public Optional<AccountResponse> updateAccount(Long id, UpdateAccountRequest request){
        return accountRepository.findById(id)
               .map(existing -> {
                existing.setHolderName(request.holderName().trim());
                existing.setEmail(request.email().trim().toLowerCase());
                existing.setBalancePaise(Math.max(0L, request.balanceRupees()) * 100L);
                existing.setActive(request.active());

                AccountEntity saved = accountRepository.save(existing);
                return AccountResponse.fromEntity(saved);
               });
    }
    
    public boolean deleteAccount(Long id){
        if(!accountRepository.existsById(id)){
            return false;
        }
        accountRepository.deleteById(id);
        return true;
    }
}
