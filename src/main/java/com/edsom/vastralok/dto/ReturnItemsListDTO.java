package com.edsom.vastralok.dto;

import com.edsom.vastralok.entity.OrderItem;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class ReturnItemsListDTO {

    @NotNull
    private Long orderItemId;
    @NotNull
    private int quantity;
//    private Long orderId;

    public ReturnItemsListDTO() {
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

//    public Long getOrderId() {
//        return orderId;
//    }
//
//    public void setOrderId(Long orderId) {
//        this.orderId = orderId;
//    }
}
