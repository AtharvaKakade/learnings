package com.edsom.vastralok.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionResponseDto {
    private TransactionBody body;
    private String statusCode;
    private int statusCodeValue;

    public TransactionBody getBody() {
        return body;
    }

    public void setBody(TransactionBody body) {
        this.body = body;
    }

    public String getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public int getStatusCodeValue() {
        return statusCodeValue;
    }

    public void setStatusCodeValue(int statusCodeValue) {
        this.statusCodeValue = statusCodeValue;
    }

    @Override
    public String toString() {
        return "TransactionResponseDto{" +
                "body=" + body +
                ", statusCode='" + statusCode + '\'' +
                ", statusCodeValue=" + statusCodeValue +
                '}';
    }
}


