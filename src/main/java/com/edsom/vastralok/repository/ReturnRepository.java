package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Order;
import com.edsom.vastralok.entity.Product;
import com.edsom.vastralok.entity.ReturnRequest;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.enums.ReturnStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnRepository extends JpaRepository<ReturnRequest, Long> {

    @Query("SELECT rr FROM ReturnRequest rr WHERE rr.product.brand.user = :user")
    Page<ReturnRequest> findAllByMerchant(@Param("user") User user, Pageable pageable);

    @Query("SELECT rr FROM ReturnRequest rr WHERE rr.product.brand.user = :user AND rr.returnStatus =:status")
    Page<ReturnRequest> findAllByMerchant(@Param("user") User user, ReturnStatus status, Pageable pageable);
    List<ReturnRequest> findByReturnStatus(ReturnStatus returnStatus);

    @Query("SELECT COALESCE(SUM(r.quantity), 0) FROM ReturnRequest r WHERE r.order = :order AND r.product = :product")
    Integer findTotalReturnedQuantityByOrderAndProduct(@Param("order") Order order, @Param("product") Product product);






}
