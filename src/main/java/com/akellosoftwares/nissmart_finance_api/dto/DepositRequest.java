package com.akellosoftwares.nissmart_finance_api.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class DepositRequest {
    private UUID userId;
    private BigDecimal amount;
}
