package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Order;
import com.edsom.vastralok.entity.Transactions;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepo extends JpaRepository<Order, Long> {
    Page<Order> findByUser(User user, Pageable pageable);
    Optional<Order> findByPaymentOrderId(Transactions paymentOrderId);

    Optional<Order> findByIdAndUser(Long id,User user);

    @Query("SELECT DISTINCT o FROM Order o " +
            "JOIN o.orderItems oi " +
            "JOIN oi.product p " +
            "JOIN p.brand b " +
            "WHERE b.user = :merchantId AND (:status IS NULL OR o.status = :status)")
    Page<Order> findAllOrdersByMerchantId(@Param("merchantId") User merchantId, OrderStatus status, Pageable pageable);
}
