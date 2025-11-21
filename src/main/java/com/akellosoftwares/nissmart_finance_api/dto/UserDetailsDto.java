package com.akellosoftwares.nissmart_finance_api.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDetailsDto {
    private UUID id;
    private String name;
    private String email;
    private String accountNo;
    private BigDecimal walletBalance;
}
