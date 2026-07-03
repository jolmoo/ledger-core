package org.fintech.ledgercore.application.service;

import org.fintech.ledgercore.application.dto.TransferRequest;
import org.fintech.ledgercore.application.dto.TransferResponse;
import org.fintech.ledgercore.domain.exception.InsufficientFundsException;
import org.fintech.ledgercore.domain.model.Money;
import org.fintech.ledgercore.application.dto.TransactionCompletedEvent;
import org.fintech.ledgercore.infrastructure.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.fintech.ledgercore.infrastructure.persistence.AccountEntity;
import org.fintech.ledgercore.infrastructure.persistence.AccountRepository;
import org.fintech.ledgercore.infrastructure.persistence.TransactionEntity;
import org.fintech.ledgercore.infrastructure.persistence.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final RabbitTemplate rabbitTemplate;

    public TransferService(AccountRepository aR, TransactionRepository tR, RabbitTemplate rT) {
        this.accountRepository = aR;
        this.transactionRepository = tR;
        this.rabbitTemplate = rT;
    }

    @Transactional
    public TransferResponse executeTransfer(TransferRequest request) {

        AccountEntity sourceEntity = accountRepository.findByIdForUpdate(request.getSourceAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));

        AccountEntity destinationEntity = accountRepository.findByIdForUpdate(request.getDestinationAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));

        Money sourceBalance = new Money(sourceEntity.getBalance(), sourceEntity.getCurrency());
        Money destinationBalance = new Money(destinationEntity.getBalance(), destinationEntity.getCurrency());
        Money transferAmount = new Money(request.getAmount(), sourceEntity.getCurrency());

        if (sourceBalance.isLessThan(transferAmount)) {
            throw new InsufficientFundsException("Insufficient funds in the source account to complete the transaction");
        }

        Money newSourceBalance = sourceBalance.subtract(transferAmount);
        Money newDestinationBalance = destinationBalance.add(transferAmount);

        sourceEntity.setBalance(newSourceBalance.getAmount());
        destinationEntity.setBalance(newDestinationBalance.getAmount());

        accountRepository.save(sourceEntity);
        accountRepository.save(destinationEntity);

        TransactionEntity transaction = TransactionEntity.builder()
                .transactionId("tx_" + UUID.randomUUID().toString().substring(0, 8))
                .sourceAccountId(sourceEntity.getAccountId())
                .destinationAccountId(destinationEntity.getAccountId())
                .amount(transferAmount.getAmount())
                .description(request.getDescription())
                .timestamp(LocalDateTime.now())
                .status("COMPLETED")
                .build();

        transactionRepository.save(transaction);

        TransactionCompletedEvent event = new TransactionCompletedEvent(
                transaction.getTransactionId(),
                transaction.getSourceAccountId(),
                transaction.getDestinationAccountId(),
                transaction.getAmount(),
                sourceEntity.getCurrency(),
                transaction.getTimestamp().toString()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                event
        );

        return TransferResponse.builder()
                .transactionId(transaction.getTransactionId())
                .status(transaction.getStatus())
                .amount(transaction.getAmount())
                .currency(sourceEntity.getCurrency())
                .timestamp(transaction.getTimestamp())
                .build();
    }
}