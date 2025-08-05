package com.fusion.Dtos;

import com.fusion.enums.ClientType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class InvoiceDTO {
    @NotBlank(message = "Invoice type mandatory")
    @NotNull(message = "Invoice type mandatory")
    String invoiceType;
    @NotBlank(message = "Beneficiary mandatory")
    @NotBlank(message = "Beneficiary mandatory")
    String beneAccountNo;
    @NotBlank(message = "IFSC mandatory")
    @NotBlank(message = "IFSC mandatory")
    String ifsc;
    @NotBlank(message = "Amount mandatory")
    @NotBlank(message = "Amount mandatory")
    String invoiceAmount;
    @NotBlank(message = "Client Id mandatory")
    Long id;
    @NotBlank(message = "Client type mandatory")
    @NotBlank(message = "Client type mandatory")
    ClientType clientType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getInvoiceType() {
        return invoiceType;
    }

    public void setInvoiceType(String invoiceType) {
        this.invoiceType = invoiceType;
    }

    public String getBeneAccountNo() {
        return beneAccountNo;
    }

    public void setBeneAccountNo(String beneAccountNo) {
        this.beneAccountNo = beneAccountNo;
    }

    public String getIfsc() {
        return ifsc;
    }

    public void setIfsc(String ifsc) {
        this.ifsc = ifsc;
    }

    public String getInvoiceAmount() {
        return invoiceAmount;
    }

    public void setInvoiceAmount(String invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }

    public ClientType getClientType() {
        return clientType;
    }

    public void setClientType(ClientType clientType) {
        this.clientType = clientType;
    }
}
