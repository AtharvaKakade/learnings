package com.edsom.vastralok.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RefundTransactionDto {

    @JsonProperty("cf_payment_id")
    private String cfPaymentId;

    @JsonProperty("cf_refund_id")
    private String cfRefundId;

    @JsonProperty("charges_currency")
    private String chargesCurrency;


    private String entity;

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("processed_at")
    private String processedAt;

    @JsonProperty("refund_amount")
    private double refundAmount;

    @JsonProperty("refund_arn")
    private String refundArn;

    @JsonProperty("refund_charge")
    private double refundCharge;

    @JsonProperty("refund_currency")
    private String refundCurrency;

    @JsonProperty("refund_id")
    private String refundId;

    @JsonProperty("refund_mode")
    private String refundMode;

    @JsonProperty("refund_note")
    private String refundNote;

    @JsonProperty("refund_status")
    private String refundStatus;

    @JsonProperty("refund_type")
    private String refundType;

    @JsonProperty("status_description")
    private String statusDescription;

    // Getters and Setters
    // (Omit refund_speed, refund_splits, metadata as per your earlier request)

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

    public String getEntity() {
        return entity;
    }

    public void setEntity(String entity) {
        this.entity = entity;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(String processedAt) {
        this.processedAt = processedAt;
    }

    public double getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(double refundAmount) {
        this.refundAmount = refundAmount;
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

    public String getRefundId() {
        return refundId;
    }

    public void setRefundId(String refundId) {
        this.refundId = refundId;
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

    @Override
    public String toString() {
        return "RefundTransactionDto{" +
                "cfPaymentId='" + cfPaymentId + '\'' +
                ", cfRefundId='" + cfRefundId + '\'' +
                ", chargesCurrency='" + chargesCurrency + '\'' +
                ", entity='" + entity + '\'' +
                ", orderId='" + orderId + '\'' +
                ", processedAt=" + processedAt +
                ", refundAmount=" + refundAmount +
                ", refundArn='" + refundArn + '\'' +
                ", refundCharge=" + refundCharge +
                ", refundCurrency='" + refundCurrency + '\'' +
                ", refundId='" + refundId + '\'' +
                ", refundMode='" + refundMode + '\'' +
                ", refundNote='" + refundNote + '\'' +
                ", refundStatus='" + refundStatus + '\'' +
                ", refundType='" + refundType + '\'' +
                ", statusDescription='" + statusDescription + '\'' +
                '}';
    }
}
