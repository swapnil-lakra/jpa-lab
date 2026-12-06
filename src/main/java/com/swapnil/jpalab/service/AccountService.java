package com.swapnil.jpalab.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.swapnil.jpalab.dto.AccountResponse;
import com.swapnil.jpalab.dto.AccountTransactionsSummaryResponse;
import com.swapnil.jpalab.dto.CreateAccountRequest;
import com.swapnil.jpalab.dto.CreateTransactionRequest;
import com.swapnil.jpalab.dto.TransactionResponse;
import com.swapnil.jpalab.dto.TransferRequest;
import com.swapnil.jpalab.dto.TransferResponse;
import com.swapnil.jpalab.dto.UpdateAccountRequest;
import com.swapnil.jpalab.model.AccountEntity;
import com.swapnil.jpalab.model.TransactionEntity;
import com.swapnil.jpalab.model.TransactionType;
import com.swapnil.jpalab.repository.AccountRepository;
import com.swapnil.jpalab.repository.TransactionRepository;

@Service 
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(
        AccountRepository accountRepository, 
        TransactionRepository transactionRepository){
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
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

    @Transactional(readOnly = true) 
    public List<AccountResponse> getAllAccounts(){
        return accountRepository.findAll().stream()
               .map(AccountResponse::fromEntity)
               .toList();
    }

    // 1. N+1 Baseline: 1 query for accounts + 1 query per account for transactions
    @Transactional(readOnly = true)
    public List<AccountTransactionsSummaryResponse> getAllAccountsWithTransactionsNPlusOne(){
        return accountRepository.findAll().stream()
               .map(this::toSummaryResponse)
               .toList();
    }
    
    // 2. Optimized: Single LEFT JOIN FETCH query for accounts + transactions
    @Transactional(readOnly = true)
    public List<AccountTransactionsSummaryResponse> getAllAccountsWithTransactionsJoinFetch(){
        return accountRepository.findAllWithTransactions().stream()
               .map(this::toSummaryResponse)
               .toList();
    }

    @Transactional(readOnly = true)
    public Optional<AccountResponse> getAccountById(Long id){
        return accountRepository.findById(id)
               .map(AccountResponse::fromEntity);
    }

    @Transactional 
    public TransferResponse transferFund(TransferRequest request){
        if(request.fromAccountId().equals(request.toAccountId())){
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }

        long amountPaise = request.amountRupees() * 100L;

        AccountEntity sender = accountRepository.findById(request.fromAccountId())
                               .orElseThrow(() -> new IllegalArgumentException(
                                "Sender account not found: " + request.fromAccountId()
                               ));
        
        AccountEntity receiver = accountRepository.findById(request.toAccountId())
                                 .orElseThrow(() -> new IllegalArgumentException(
                                    "Receiver account not found: " + request.toAccountId()
                                 ));
        if(sender == null || receiver == null){
            throw new IllegalArgumentException("Sender or receiver account not found");
        }

        if(!sender.isActive() || !receiver.isActive()){
            throw new IllegalArgumentException("Both sender and receiver accounts must be active");
        }

        if(sender.getBalancePaise() < amountPaise){
            throw new IllegalArgumentException("Insufficient balance in sender account");
        }

        sender.setBalancePaise(sender.getBalancePaise() - amountPaise);
        receiver.setBalancePaise(receiver.getBalancePaise() + amountPaise);

        String cleanDesc = request.description().trim();
        TransactionEntity debitTx = new TransactionEntity(
            TransactionType.DEBIT,
            amountPaise,
            cleanDesc,
            Instant.now());
        debitTx.setAccount(sender);
        sender.addTransaction(debitTx);

        TransactionEntity creditTx = new TransactionEntity(
            TransactionType.CREDIT,
            amountPaise,
            cleanDesc, 
            Instant.now());
        creditTx.setAccount(receiver);
        receiver.addTransaction(creditTx);

        //accountRepository.save(sender);
        //accountRepository.save(receiver);
        transactionRepository.save(debitTx);
        transactionRepository.save(creditTx);

        return new TransferResponse(
            sender.getId(),
            receiver.getId(),
            request.amountRupees(),
            amountPaise,
            sender.getBalancePaise() / 100L,
            receiver.getBalancePaise() / 100L,
            cleanDesc);
    }

    public List<TransactionResponse> getTransactionsByAccountId(Long accountId){
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
               .map(TransactionResponse::fromEntity)
               .toList();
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

    public Optional<TransactionResponse> recordTransaction(
        Long accountId,
        CreateTransactionRequest request){
            return accountRepository.findById(accountId).map(account -> {
                long amountPaise = Math.max(0L, request.amountRupees()) * 100L;
                long updatedBalance = request.type() == TransactionType.DEBIT
                     ? Math.max(0L, account.getBalancePaise() - amountPaise)
                     : account.getBalancePaise() + amountPaise;

                account.setBalancePaise(updatedBalance);

                TransactionEntity tx = new TransactionEntity(
                    request.type(), 
                    amountPaise,
                    request.description().trim(), 
                    Instant.now());
                
                account.addTransaction(tx);

                TransactionEntity savedTx = transactionRepository.save(tx);
                accountRepository.save(account);
                return TransactionResponse.fromEntity(savedTx);
            });
    }
    
    public boolean deleteAccount(Long id){
        if(!accountRepository.existsById(id)){
            return false;
        }
        accountRepository.deleteById(id);
        return true;
    }

    private AccountTransactionsSummaryResponse toSummaryResponse(AccountEntity account){
        List<TransactionResponse> txList = account.getTransactions().stream()
            .map(TransactionResponse::fromEntity)
            .toList();
        return new AccountTransactionsSummaryResponse(
            account.getId(),
            account.getHolderName(),
            account.getBalancePaise() / 100L,
            txList.size(),
            txList);
    }
    
}
