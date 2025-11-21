package com.akellosoftwares.nissmart_finance_api.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.akellosoftwares.nissmart_finance_api.entity.TransferRequest;


public interface TransferRequestRepository extends JpaRepository<TransferRequest, UUID> {
    Optional<TransferRequest> findByIdempotencyKey(String idempotencyKey);
}
