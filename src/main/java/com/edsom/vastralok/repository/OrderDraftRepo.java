package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.OrderDraft;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OrderDraftRepo extends JpaRepository<OrderDraft, Long> {
    Optional<OrderDraft> findByPaymentOrderId(String paymentOrderId);

    @Transactional
    @Modifying
    @Query("DELETE FROM OrderDraft t WHERE t.createdAt < :cutoff AND t.isOrdered=true")
    void deleteOrderDraftsOlderThan(@Param("cutoff") LocalDateTime cutoff);

    @Transactional
    @Modifying
    @Query("DELETE FROM OrderDraft t WHERE t.createdAt < :cutoff AND t.isOrdered=false")
    void deleteOrderDraftsOlderThanAndFalse(@Param("cutoff") LocalDateTime cutoff);
}
