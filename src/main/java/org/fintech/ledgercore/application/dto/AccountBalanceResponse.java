package org.fintech.ledgercore.application.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Builder
@Data
public class AccountBalanceResponse {
    private String accountId;
    private BigDecimal balance;
    private String currency;
}