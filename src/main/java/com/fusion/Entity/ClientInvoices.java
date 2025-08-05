package com.fusion.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class ClientInvoices {
    @Id
    String invoiceId;

    String invoiceType;
    String beneAccountNo;
    String ifsc;
    String invoiceAmount;

        @JsonIgnore
    @ManyToOne()
    @JoinColumn(name = "individual_client_details_id")
    private IndividualClient individualClient;

    @JsonIgnore
    @ManyToOne()
    @JoinColumn(name = "business_client_details_id")
    private BusinessClient businessClient;

    public ClientInvoices() {
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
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

    public IndividualClient getIndividualClient() {
        return individualClient;
    }

    public void setIndividualClient(IndividualClient individualClient) {
        this.individualClient = individualClient;
    }

    public BusinessClient getBusinessClient() {
        return businessClient;
    }

    public void setBusinessClient(BusinessClient businessClient) {
        this.businessClient = businessClient;
    }
}
