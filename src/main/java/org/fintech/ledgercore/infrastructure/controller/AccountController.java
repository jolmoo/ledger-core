package org.fintech.ledgercore.infrastructure.controller;

import org.fintech.ledgercore.application.dto.AccountBalanceResponse;
import org.fintech.ledgercore.application.dto.AccountRequest;
import org.fintech.ledgercore.application.dto.AccountResponse;
import org.fintech.ledgercore.application.dto.TransferResponse;
import org.fintech.ledgercore.application.service.AccountService;
import org.fintech.ledgercore.application.service.TransactionQueryService; // Import nuevo
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;
    private final TransactionQueryService transactionQueryService; // Añadido

    public AccountController(AccountService accountService, TransactionQueryService transactionQueryService) {
        this.accountService = accountService;
        this.transactionQueryService = transactionQueryService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestBody AccountRequest request) {
        AccountResponse response = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountBalanceResponse> getBalance(@PathVariable String accountId) {
        AccountBalanceResponse response = accountService.getAccountBalance(accountId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<Page<TransferResponse>> getTransactions(
            @PathVariable String accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<TransferResponse> response = transactionQueryService.getAccountTransactions(accountId, page, size);
        return ResponseEntity.ok(response);
    }
}