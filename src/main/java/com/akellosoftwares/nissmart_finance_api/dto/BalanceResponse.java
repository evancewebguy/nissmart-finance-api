package com.akellosoftwares.nissmart_finance_api.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class BalanceResponse {
    private UUID userId;
    private BigDecimal balance;
}
