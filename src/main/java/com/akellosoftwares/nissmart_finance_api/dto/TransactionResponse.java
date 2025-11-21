package com.akellosoftwares.nissmart_finance_api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long transactionId;
    private UUID userId;
    private UUID fromUserId; 
    private UUID toUserId; 
    private String type; // DEPOSIT, TRANSFER, WITHDRAW
    private BigDecimal amount;
    private String status; // COMPLETED, PENDING, FAILED
    private LocalDateTime timestamp;
}
