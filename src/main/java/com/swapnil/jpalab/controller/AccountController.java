package com.swapnil.jpalab.controller;

import java.net.URI;
import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.swapnil.jpalab.dto.AccountResponse;
import com.swapnil.jpalab.dto.CreateAccountRequest;
import com.swapnil.jpalab.model.AccountEntity;
import com.swapnil.jpalab.repository.AccountRepository;

@RestController
@RequestMapping("/api/accounts")  
public class AccountController {
    private final AccountRepository accountRepository;

    public AccountController(AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    @PostMapping 
    public ResponseEntity<AccountResponse> create(@RequestBody CreateAccountRequest request){
        if(request == null 
        || request.holderName() == null || request.holderName().isBlank()
        || request.email() == null || request.email().isBlank()){
            return ResponseEntity.badRequest().build();
        }

        long paise = Math.max(0L, request.initialDepositRupees()) * 100L;
        AccountEntity entity = new AccountEntity(
            request.holderName().trim(),
            request.email().trim().toLowerCase(),
            paise,
            true,
            Instant.now());

        AccountEntity saved = accountRepository.save(entity);
        return ResponseEntity
               .created(URI.create("/api/accounts"+saved.getId()))
               .body(AccountResponse.fromEntity(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getById(@PathVariable Long id){
        return accountRepository.findById(id)
               .map(AccountResponse::fromEntity)
               .map(ResponseEntity::ok)
               .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
