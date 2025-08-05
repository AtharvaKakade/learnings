package com.fusion.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fusion.enums.PaymentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
public class PaymentDetails {

    @ManyToOne()
    @JoinColumn(name = "invoiceId")
    ClientInvoices invoice;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Pattern(regexp = "^[0-9]{9,18}$", message = "Bank account number must be between 9 to 18 digits")
    private String accountNumber;
    @NotNull
    private String Name;
    @NotNull(message = "bank name is necessary")
    private String bankName;
    @Pattern(regexp = "^[A-Z]{4}[A-Z0-9]{7,18}$", message = "Invalid UTR number format")
    @Column(unique = true, nullable = false)
    private String utrNumber;
    @NotNull
    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format")
    private String ifscCode;
    @NotNull(message = "uploading a screenshot of payment is necessary")
    @Column(name = "payment_proof")
    private String filePath;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.IN_PROGRESS;

    @ManyToOne
    @JoinColumn(name = "users_id")
    private Users markedByUser;


    private String comment;

    public PaymentDetails() {
    }

    public ClientInvoices getInvoice() {
        return invoice;
    }

    public void setInvoice(ClientInvoices invoice) {
        this.invoice = invoice;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Users getMarkedByUser() {
        return markedByUser;
    }

    public void setMarkedByUser(Users markedByUser) {
        this.markedByUser = markedByUser;
    }

    public @Pattern(regexp = "^[0-9]{9,18}$", message = "Bank account number must be between 9 to 18 digits") String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(@Pattern(regexp = "^[0-9]{9,18}$", message = "Bank account number must be between 9 to 18 digits") String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public @NotNull String getName() {
        return Name;
    }

    public void setName(@NotNull String name) {
        Name = name;
    }

    public @NotNull(message = "bank name is necessary") String getBankName() {
        return bankName;
    }


    public void setBankName(@NotNull(message = "bank name is necessary") String bankName) {
        this.bankName = bankName;
    }

    public @Pattern(regexp = "^[A-Z]{4}[A-Z0-9]{7,18}$", message = "Invalid UTR number format") String getUtrNumber() {
        return utrNumber;
    }

    public void setUtrNumber(@Pattern(regexp = "^[A-Z]{4}[A-Z0-9]{7,18}$", message = "Invalid UTR number format") String utrNumber) {
        this.utrNumber = utrNumber;
    }

    public @NotNull @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format") String getIfscCode() {
        return ifscCode;
    }

    public void setIfscCode(@NotNull @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format") String ifscCode) {
        this.ifscCode = ifscCode;
    }

    public @NotNull(message = "uploading a screenshot of payment is necessary") String getFilePath() {
        return filePath;
    }

    public void setFilePath(@NotNull(message = "uploading a screenshot of payment is necessary") String filePath) {
        this.filePath = filePath;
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
}
