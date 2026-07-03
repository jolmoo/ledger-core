package org.fintech.ledgercore.application.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Builder
@Data
public class AccountResponse {
    private String accountId;
    private String iban;
    private BigDecimal balance;
    private String status;
}

