package com.akellosoftwares.nissmart_finance_api.controller;

import com.akellosoftwares.nissmart_finance_api.dto.*;
import com.akellosoftwares.nissmart_finance_api.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * POST /deposit
     * Simulate deposit
     */
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@RequestBody DepositRequest request) {
        TransactionResponse response = transactionService.deposit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /transfer
     * Internal transfer
     */
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@RequestBody TransferRequestDto request) {
        TransactionResponse response = transactionService.transfer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /withdraw
     * Simulate withdrawal
     */
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@RequestBody WithdrawRequest request) {
        TransactionResponse response = transactionService.withdraw(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /balance/{user_id}
     */
    @GetMapping("/balance/{userId}")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable UUID userId) {
        BalanceResponse response = transactionService.getBalance(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /transactions/{user_id}
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(@PathVariable UUID userId) {
        List<TransactionResponse> response = transactionService.getTransactions(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /transactions
     */
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        List<TransactionResponse> response = transactionService.getAllTransactions();
        return ResponseEntity.ok(response);
    }

}
