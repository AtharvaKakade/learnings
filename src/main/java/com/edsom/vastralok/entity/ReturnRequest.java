package com.edsom.vastralok.entity;

import com.edsom.vastralok.enums.ReturnStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class ReturnRequest {

    @CreationTimestamp
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    @ManyToOne()
    @JoinColumn(name = "refundId")
    @JsonIgnoreProperties({"originalTransaction"})
    RefundTransaction refunds;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "orderId")
    @JsonBackReference
    private Order order;
    private int quantity;
    @ManyToOne
    @JoinColumn(name = "productId")
    @JsonIgnoreProperties("variants")
    private Product product;
    private BigDecimal refundAmount;
    @Enumerated(EnumType.STRING)
    @Column(name = "return_status")
    private ReturnStatus returnStatus;

    public ReturnRequest() {
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public ReturnStatus getRefundStatus() {
        return returnStatus;
    }

    public void setRefundStatus(ReturnStatus returnStatus) {
        this.returnStatus = returnStatus;
    }

    public ReturnStatus getReturnStatus() {
        return returnStatus;
    }

    public void setReturnStatus(ReturnStatus returnStatus) {
        this.returnStatus = returnStatus;
    }

    public RefundTransaction getRefunds() {
        return refunds;
    }

    public void setRefunds(RefundTransaction refunds) {
        this.refunds = refunds;
    }
}
