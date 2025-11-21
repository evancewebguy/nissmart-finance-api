package com.akellosoftwares.nissmart_finance_api.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

import com.akellosoftwares.nissmart_finance_api.entity.Wallet;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Data
public class TransferRequestDto {
    private UUID fromUserId;
    private UUID toUserId;
    private BigDecimal amount;

    @ManyToOne
    @JoinColumn(name = "from_wallet_id")
    private Wallet fromWallet;

    @ManyToOne
    @JoinColumn(name = "to_wallet_id")
    private Wallet toWallet;

}
