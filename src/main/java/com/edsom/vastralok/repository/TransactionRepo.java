package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Transactions;
import com.edsom.vastralok.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepo extends JpaRepository<Transactions, String> {

    List<Transactions> findByStatusAndCreatedAtBefore(TransactionStatus status, LocalDateTime cutoffTime);
}
