package com.akellosoftwares.nissmart_finance_api.service;

import com.akellosoftwares.nissmart_finance_api.dto.*;

import java.util.List;
import java.util.UUID;


public interface TransactionService {

    TransactionResponse deposit(DepositRequest request);

    TransactionResponse withdraw(WithdrawRequest request);

    TransactionResponse transfer(TransferRequestDto request);

    BalanceResponse getBalance(UUID userId);

    List<TransactionResponse> getTransactions(UUID userId);

    List<TransactionResponse> getAllTransactions();
}
