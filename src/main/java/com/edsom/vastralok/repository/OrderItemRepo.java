package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Order;
import com.edsom.vastralok.entity.OrderItem;
import com.edsom.vastralok.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderItemRepo extends JpaRepository<OrderItem, Long> {

    @Query("SELECT COUNT(oi) > 0 FROM OrderItem oi WHERE oi.order.user.id = :userId AND oi.product.id = :productId")
    boolean hasUserPurchasedProduct(@Param("userId") Long userId, @Param("productId") Long productId);
    @Query("SELECT oi FROM OrderItem oi " +
            "JOIN FETCH oi.order o " +
            "JOIN oi.product p " +
            "JOIN p.brand b " +
            "WHERE b.user.id = :merchantId")
    Page<OrderItem> findAllByMerchantId(@Param("merchantId") Long merchantId, Pageable pageable);

    @Query("SELECT oi FROM OrderItem oi " +
            "JOIN FETCH oi.order o " +
            "JOIN oi.product p " +
            "JOIN p.brand b " +
            "WHERE b.user.id = :merchantId " +
            "AND (:status IS NULL OR o.status = :status)")
    Page<OrderItem> findAllByMerchantIdAndOptionalStatus(@Param("merchantId") Long merchantId,
                                                         @Param("status") OrderStatus status,
                                                         Pageable pageable);


    OrderItem findByIdAndOrder(Long id, Order order);

}
