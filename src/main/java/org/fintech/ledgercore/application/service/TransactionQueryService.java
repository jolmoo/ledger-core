package org.fintech.ledgercore.application.service;

import org.fintech.ledgercore.application.dto.TransferResponse;
import org.fintech.ledgercore.infrastructure.persistence.TransactionEntity;
import org.fintech.ledgercore.infrastructure.persistence.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionQueryService {

    private final TransactionRepository transactionRepository;

    public TransactionQueryService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public Page<TransferResponse> getAccountTransactions(String accountId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());

        Page<TransactionEntity> entities = transactionRepository
                .findBySourceAccountIdOrDestinationAccountId(accountId, accountId, pageable);

        return entities.map(entity -> TransferResponse.builder()
                .transactionId(entity.getTransactionId())
                .status(entity.getStatus())
                .amount(entity.getAmount())
                .timestamp(entity.getTimestamp())
                .build());
    }
}