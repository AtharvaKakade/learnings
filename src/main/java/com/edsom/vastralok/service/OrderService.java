package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.CheckoutDTO;
import com.edsom.vastralok.dto.TransactionDto;
import com.edsom.vastralok.entity.OrderDraft;
import com.edsom.vastralok.entity.Transactions;
import com.edsom.vastralok.enums.OrderStatus;

public interface OrderService {

    ApiResponse<?> createCheckoutDraft(String email, CheckoutDTO checkoutDTO);

    ApiResponse<?> myOrders(String email, int page, int pageSize);

    ApiResponse<?> merchantsSoldItems(String email,OrderStatus status, int page, int pageSize);

    void transactionUpdate(TransactionDto transactionBody);

    void transactionStatusScheduling();

    ApiResponse<?> getOrderByID(Long orderId);

    ApiResponse<?> updateOrderStatus(OrderStatus status, Long id);

    ApiResponse<?> merchantsOrders(String email,  int page, int pageSize, OrderStatus status);

    void clearOrderedCarts();

    void clearOrderDraft();

    void clearOrderDraftfalse();
}
