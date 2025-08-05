package com.edsom.vastralok.entity;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "refund_transaction")
public class RefundTransaction {

    @Id
    private String refundId;
    private String cfPaymentId;
    private String cfRefundId;
    private String chargesCurrency;
    @CreationTimestamp
    private LocalDateTime createdAt;
    private double refundAmount;
    @ManyToOne
    @JoinColumn(name = "transactionId")
    private Transactions originalTransaction;
    @ManyToOne
    @JoinColumn(name = "return_requests")
    @JsonBackReference
    private ReturnRequest returnRequest;
    private LocalDateTime processedAt;
    private String refundArn;
    private double refundCharge;
    private String refundCurrency;
    private String refundMode;
    private String refundNote;
    private String refundStatus;
    private String refundType;
    private String statusDescription;
    private LocalDateTime updatedAt;

    public RefundTransaction() {
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Getters and setters


    public ReturnRequest getReturnRequest() {
        return returnRequest;
    }

    public void setReturnRequest(ReturnRequest returnRequest) {
        this.returnRequest = returnRequest;
    }

    public String getRefundId() {
        return refundId;
    }

    public void setRefundId(String refundId) {
        this.refundId = refundId;
    }

    public String getCfPaymentId() {
        return cfPaymentId;
    }

    public void setCfPaymentId(String cfPaymentId) {
        this.cfPaymentId = cfPaymentId;
    }

    public String getCfRefundId() {
        return cfRefundId;
    }

    public void setCfRefundId(String cfRefundId) {
        this.cfRefundId = cfRefundId;
    }

    public String getChargesCurrency() {
        return chargesCurrency;
    }

    public void setChargesCurrency(String chargesCurrency) {
        this.chargesCurrency = chargesCurrency;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public double getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(double refundAmount) {
        this.refundAmount = refundAmount;
    }

    public Transactions getOriginalTransaction() {
        return originalTransaction;
    }

    public void setOriginalTransaction(Transactions originalTransaction) {
        this.originalTransaction = originalTransaction;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public String getRefundArn() {
        return refundArn;
    }

    public void setRefundArn(String refundArn) {
        this.refundArn = refundArn;
    }

    public double getRefundCharge() {
        return refundCharge;
    }

    public void setRefundCharge(double refundCharge) {
        this.refundCharge = refundCharge;
    }

    public String getRefundCurrency() {
        return refundCurrency;
    }

    public void setRefundCurrency(String refundCurrency) {
        this.refundCurrency = refundCurrency;
    }

    public String getRefundMode() {
        return refundMode;
    }

    public void setRefundMode(String refundMode) {
        this.refundMode = refundMode;
    }

    public String getRefundNote() {
        return refundNote;
    }

    public void setRefundNote(String refundNote) {
        this.refundNote = refundNote;
    }

    public String getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(String refundStatus) {
        this.refundStatus = refundStatus;
    }

    public String getRefundType() {
        return refundType;
    }

    public void setRefundType(String refundType) {
        this.refundType = refundType;
    }

    public String getStatusDescription() {
        return statusDescription;
    }

    public void setStatusDescription(String statusDescription) {
        this.statusDescription = statusDescription;
    }
}
