package com.akellosoftwares.nissmart_finance_api.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import com.akellosoftwares.nissmart_finance_api.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserId(UUID userId);

    Optional<Transaction> findByRelatedId(UUID relatedId);
}
