package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.RefundTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefundTransactionRepository extends JpaRepository<RefundTransaction, String> {
}
