package com.edsom.vastralok.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionBody {
    private String message;
    private TransactionDto transaction;
    private String status;
    private RefundTransactionDto refund;
    private String type;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public TransactionDto getTransaction() {
        return transaction;
    }

    public void setTransaction(TransactionDto transaction) {
        this.transaction = transaction;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public RefundTransactionDto getRefund() {
        return refund;
    }

    public void setRefund(RefundTransactionDto refund) {
        this.refund = refund;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "TransactionBody{" +
                "message='" + message + '\'' +
                ", transaction=" + transaction +
                ", status='" + status + '\'' +
                ", refund=" + refund +
                ", type='" + type + '\'' +
                '}';
    }
}
