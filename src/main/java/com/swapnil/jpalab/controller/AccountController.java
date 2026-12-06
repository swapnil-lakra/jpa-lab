package com.swapnil.jpalab.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.swapnil.jpalab.dto.AccountResponse;
import com.swapnil.jpalab.dto.AccountTransactionsSummaryResponse;
import com.swapnil.jpalab.dto.CreateAccountRequest;
import com.swapnil.jpalab.dto.CreateTransactionRequest;
import com.swapnil.jpalab.dto.TransactionResponse;
import com.swapnil.jpalab.dto.TransferRequest;
import com.swapnil.jpalab.dto.TransferResponse;
import com.swapnil.jpalab.dto.UpdateAccountRequest;
import com.swapnil.jpalab.service.AccountService;

@RestController
@RequestMapping("/api/accounts")  
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateAccountRequest request){
        if(isInvalidCreate(request)){
            return ResponseEntity.badRequest().build();
        }

        try {
            AccountResponse created = accountService
                                  .createAccount(request);
            return ResponseEntity.created(URI.create("/api/accounts/"+created.id()))
               .body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequest request){
        if(request == null
           || request.fromAccountId() == null
           || request.toAccountId() == null
           || request.amountRupees() <= 0
           || request.description() == null || request.description().isBlank()){
           return ResponseEntity.badRequest().build();
        }

        try {
            TransferResponse response = accountService.transferFund(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (DataIntegrityViolationException ex){
            return ResponseEntity.status(HttpStatus.CONFLICT)
                   .body("Transaction failed due to data integrity constraint");
        }
    } 

    @PostMapping("/{id}/transactions")
    public ResponseEntity<TransactionResponse> createTransactions(
        @PathVariable Long id,
        @RequestBody CreateTransactionRequest request){
            if(request == null 
               || request.type() == null
               || request.amountRupees() <= 0
               || request.description() == null || request.description().isBlank()){
        return ResponseEntity.badRequest().build();
        }

        return accountService.recordTransaction(id, request)
               .map(res -> ResponseEntity.created(URI.create("/api/accounts/"+id+"/transactions")).body(res))
               .orElseGet(() -> ResponseEntity.notFound().build());
    }
    

    @GetMapping 
    public ResponseEntity<List<AccountResponse>> getAll(){
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getById(@PathVariable Long id){
        return accountService.getAccountById(id)
               .map(ResponseEntity::ok)
               .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@PathVariable Long id){
        if(accountService.getAccountById(id).isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(accountService.getTransactionsByAccountId(id));
    }

    @GetMapping("/with-transactions/n-plus-one")
    public List<AccountTransactionsSummaryResponse> getAccountsWithTransactionsNPlusOne(){
        return accountService.getAllAccountsWithTransactionsNPlusOne();
    }
    
    @GetMapping("/with-transactions/join-fetch")
    public List<AccountTransactionsSummaryResponse> getAccountsWithTransactionsJoinFetch(){
        return accountService.getAllAccountsWithTransactionsJoinFetch();
    }

    @GetMapping("/by-email")
    public ResponseEntity<AccountResponse> getByEmail(@RequestParam String email){
        if(email == null || email.isBlank()){
            return ResponseEntity.badRequest().build();
        }

        return accountService.findByEmail(email)
               .map(ResponseEntity::ok)
               .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/high-balance")
    public ResponseEntity<List<AccountResponse>> getHighBalance(@RequestParam(defaultValue = "1000") long minRupees){
        return ResponseEntity.ok(accountService.findHighBalanceActiveAccounts(minRupees));
    }

    @GetMapping("/search")
    public ResponseEntity<List<AccountResponse>> searchByName(@RequestParam String name){
        if(name == null || name.isBlank()){
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(accountService.searchByHolderName(name));
    }

    @GetMapping("/filter")
    public ResponseEntity<List<AccountResponse>> filter(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Long minRupees){
        return ResponseEntity.ok(accountService.filterAccounts(active, minRupees));
    }

    @GetMapping("/summary/total-balance")
    public ResponseEntity<Map<String, Object>> totalBalance(@RequestParam(defaultValue = "true") boolean active){
        long totalRupees = accountService.getTotalBalanceRupeesByStatus(active);
        return ResponseEntity.ok(Map.of(
            "active", active,
            "totalBalanceRupees", totalRupees));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> update(@PathVariable Long id, @RequestBody UpdateAccountRequest request){
        if(isInvalidUpdate(request)){
            return ResponseEntity.badRequest().build();
        }

        return accountService.updateAccount(id, request)
               .map(ResponseEntity::ok)
               .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        if(!accountService.deleteAccount(id)){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    private boolean isInvalidCreate(CreateAccountRequest request){
        return request == null 
               || request.holderName() == null 
               || request.holderName().isBlank() 
               || request.email() == null
               || request.email().isBlank();
    }

    private boolean isInvalidUpdate(UpdateAccountRequest request){
        return request == null 
               || request.holderName() == null 
               || request.holderName().isBlank() 
               || request.email() == null
               || request.email().isBlank();
    }
}
