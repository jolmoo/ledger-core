package org.fintech.ledgercore.application.service;

import org.fintech.ledgercore.application.dto.AccountBalanceResponse;
import org.fintech.ledgercore.application.dto.AccountRequest;
import org.fintech.ledgercore.application.dto.AccountResponse;
import org.fintech.ledgercore.infrastructure.persistence.AccountEntity;
import org.fintech.ledgercore.infrastructure.persistence.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        String accountId = "acc_" + UUID.randomUUID().toString().substring(0, 8);
        String fakeIban = "ES21" + String.format("%020d", (long) (Math.random() * 1_000_000_000_000_000_000L));

        AccountEntity entity = AccountEntity.builder()
                .accountId(accountId)
                .iban(fakeIban)
                .balance(request.getInitialBalance())
                .currency(request.getCurrency() != null ? request.getCurrency() : "EUR")
                .status("ACTIVE")
                .build();

        accountRepository.save(entity);

        return AccountResponse.builder()
                .accountId(entity.getAccountId())
                .iban(entity.getIban())
                .balance(entity.getBalance())
                .status(entity.getStatus())
                .build();
    }

    @Transactional(readOnly = true)
    public AccountBalanceResponse getAccountBalance(String accountId) {
        AccountEntity entity = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        return AccountBalanceResponse.builder()
                .accountId(entity.getAccountId())
                .balance(entity.getBalance())
                .currency(entity.getCurrency())
                .build();
    }
}