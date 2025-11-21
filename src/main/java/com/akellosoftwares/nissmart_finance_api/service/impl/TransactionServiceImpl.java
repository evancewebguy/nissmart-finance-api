package com.akellosoftwares.nissmart_finance_api.service.impl;

import com.akellosoftwares.nissmart_finance_api.dto.*;
import com.akellosoftwares.nissmart_finance_api.entity.Transaction;
import com.akellosoftwares.nissmart_finance_api.entity.TransferRequest;
import com.akellosoftwares.nissmart_finance_api.entity.Wallet;
import com.akellosoftwares.nissmart_finance_api.repository.TransactionRepository;
import com.akellosoftwares.nissmart_finance_api.repository.TransferRequestRepository;
import com.akellosoftwares.nissmart_finance_api.repository.WalletRepository;
import com.akellosoftwares.nissmart_finance_api.service.TransactionService;
import com.akellosoftwares.nissmart_finance_api.exception.InsufficientBalanceException;
import com.akellosoftwares.nissmart_finance_api.exception.TransactionNotFoundException;
import com.akellosoftwares.nissmart_finance_api.exception.WalletNotFoundException;
import org.springframework.data.domain.Sort;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final TransferRequestRepository transferRequestRepository;


    /**
     * ======================
     *        DEPOSIT
     * ======================
     */
    @Override
    @Transactional
    public TransactionResponse deposit(DepositRequest request) {

        Wallet wallet = walletRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for user: " + request.getUserId()));

        // Update balance
        wallet.setCachedBalance(wallet.getCachedBalance().add(request.getAmount()));
        walletRepository.save(wallet);

        // Create transaction
        Transaction tx = Transaction.builder()
                .user(wallet.getUser())                  // associate the transaction with the user
                .wallet(wallet)                          // associate the transaction with the wallet
                .amount(request.getAmount())             // the transaction amount
                .balanceAfter(wallet.getCachedBalance()) // wallet balance after the transaction
                .type(Transaction.TransactionType.CREDIT) // enum type: CREDIT, DEBIT, TRANSFER
                .status(Transaction.TransactionStatus.COMPLETED) // optional, can rely on @Builder.Default
                .timestamp(LocalDateTime.now())          // optional, can rely on @Builder.Default
                .build();


        transactionRepository.save(tx);

        return TransactionResponse.builder()
                .transactionId(tx.getId())
                .userId(wallet.getUser().getId())
                .amount(tx.getAmount())
                .type(tx.getType().name())
                .status(tx.getStatus().name())
                .timestamp(tx.getTimestamp())
                .build();
    }

    /**
     * ======================
     *       WITHDRAW
     * ======================
     */
     @Override
     @Transactional
      public TransactionResponse withdraw(WithdrawRequest request) {

        // Fetch wallet by user ID
        Wallet wallet = walletRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found"));

        // Ensure cachedBalance is not null
        BigDecimal currentBalance = wallet.getCachedBalance() != null
                ? wallet.getCachedBalance()
                : BigDecimal.ZERO;

        // Check if user has sufficient funds
        if (currentBalance.compareTo(request.getAmount()) < 0) {
                throw new InsufficientBalanceException("Insufficient balance");
        }

        // Calculate new balance
        BigDecimal newBalance = currentBalance.subtract(request.getAmount());
        wallet.setCachedBalance(newBalance);
        walletRepository.save(wallet);

        // Create transaction record
        Transaction tx = Transaction.builder()
                .user(wallet.getUser())
                .wallet(wallet)
                .amount(request.getAmount())
                .balanceAfter(newBalance)  // safe, non-null
                .type(Transaction.TransactionType.DEBIT)
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(tx);

        // Build and return response
        return TransactionResponse.builder()
                .transactionId(tx.getId())
                .userId(wallet.getUser().getId())
                .amount(tx.getAmount())
                .type(tx.getType().name())
                .timestamp(tx.getTimestamp())
                .build();
    }


    /**
     * ======================
     *       TRANSFER
     * ======================
     */
    @Override
    @Transactional
    public TransactionResponse transfer(TransferRequestDto request) {

        // Generate a deterministic key based on sender, receiver, and amount
        String idempotencyKey = request.getFromUserId() + ":" + request.getToUserId() + ":" + request.getAmount();

        // Check if a transfer with the same key exists
        Optional<TransferRequest> existingTransfer = transferRequestRepository.findByIdempotencyKey(idempotencyKey);
           if (existingTransfer.isPresent()) {
                TransferRequest tr = existingTransfer.get();

                // Calculate 5-second window
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime fiveSecondsAgo = now.minusSeconds(5);

                if (tr.getCreatedAt().isAfter(fiveSecondsAgo)) {
                        // Transfer happened within last 5 seconds → block it
                        throw new TransactionNotFoundException("Duplicate transfer detected: same request submitted within 5 seconds");
                }
           }


        // Proceed with new transfer
        Wallet fromWallet = walletRepository.findByUserId(request.getFromUserId())
                .orElseThrow(() -> new WalletNotFoundException("Sender wallet not found"));

        Wallet toWallet = walletRepository.findByUserId(request.getToUserId())
                .orElseThrow(() -> new WalletNotFoundException("Receiver wallet not found"));

        if (fromWallet.getCachedBalance().compareTo(request.getAmount()) < 0) {
                throw new InsufficientBalanceException("Insufficient balance for transfer");
        }

        // Deduct from sender
        fromWallet.setCachedBalance(fromWallet.getCachedBalance().subtract(request.getAmount()));
        walletRepository.save(fromWallet);

        // Add to receiver
        toWallet.setCachedBalance(toWallet.getCachedBalance().add(request.getAmount()));
        walletRepository.save(toWallet);

        // NEW: Save transfer request ENTITY
        TransferRequest tr = new TransferRequest();
        tr.setFromWallet(fromWallet);
        tr.setToWallet(toWallet);
        tr.setAmount(request.getAmount());
        tr.setIdempotencyKey(idempotencyKey);

        TransferRequest savedTransfer = transferRequestRepository.save(tr);

        // Save main transaction, linking to transfer request ID
        Transaction tx = Transaction.builder()
                .user(fromWallet.getUser())
                .wallet(fromWallet)
                .relatedId(savedTransfer.getId())              
                .amount(request.getAmount())
                .balanceAfter(fromWallet.getCachedBalance())
                .type(Transaction.TransactionType.TRANSFER)
                .status(Transaction.TransactionStatus.COMPLETED)        
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(tx);

        return TransactionResponse.builder()
                .transactionId(tx.getId())
                .userId(fromWallet.getUser().getId())
                .amount(tx.getAmount())
                .type(tx.getType().name())
                .timestamp(tx.getTimestamp())
                .fromUserId(fromWallet.getUser().getId())
                .toUserId(toWallet.getUser().getId())
                .build();
    }

    /**
     * ======================
     *      GET BALANCE
     * ======================
     */
    @Override
    public BalanceResponse getBalance(UUID userId) {

        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for user: " + userId));

        return BalanceResponse.builder()
                .userId(wallet.getUser().getId())
                .balance(wallet.getCachedBalance())
                .build();
    }

    /**
     * ======================
     *   GET TRANSACTION LIST
     * ======================
     */
    @Override
    public List<TransactionResponse> getTransactions(UUID userId) {

        List<Transaction> txList = transactionRepository.findByUserId(userId);

        return txList.stream()
                .map(tx -> TransactionResponse.builder()
                        .transactionId(tx.getId())
                        .userId(userId)
                        .amount(tx.getAmount())
                        .type(tx.getType().name())
                        .timestamp(tx.getTimestamp())
                        .build()
                ).toList();
    }

    /**
     * ======================
     *   GET ALL TRANSACTIONS
     * ======================
     */
     @Override
     @Transactional
     public List<TransactionResponse> getAllTransactions() {
     
         List<Transaction> txList = transactionRepository.findAll(Sort.by(Sort.Direction.DESC, "timestamp"));
     
         return txList.stream()
                 .map(tx -> {
     
                     UUID fromUserId = null;
                     UUID toUserId = null;
     
                     // Only for TRANSFER transactions
                     if (tx.getType() == Transaction.TransactionType.TRANSFER && tx.getRelatedId() != null) {
     
                         // Make sure this is the ENTITY, not the DTO
                         TransferRequest tr = transferRequestRepository
                                 .findById(tx.getRelatedId())
                                 .orElse(null);
     
                         if (tr != null) {
                             if (tr.getFromWallet() != null && tr.getFromWallet().getUser() != null) {
                                 fromUserId = tr.getFromWallet().getUser().getId();
                             }
                             if (tr.getToWallet() != null && tr.getToWallet().getUser() != null) {
                                 toUserId = tr.getToWallet().getUser().getId();
                             }
                         }
                     }
     
                     return TransactionResponse.builder()
                             .transactionId(tx.getId())
                             .userId(tx.getUser().getId())
                             .amount(tx.getAmount())
                             .type(tx.getType().name())
                             .status(tx.getStatus() != null ? tx.getStatus().name() : "PENDING")
                             .timestamp(tx.getTimestamp())
                             .fromUserId(fromUserId)
                             .toUserId(toUserId)
                             .build();
                 })
                 .toList();
     }



}
