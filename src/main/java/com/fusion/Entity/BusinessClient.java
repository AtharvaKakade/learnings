package com.fusion.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fusion.enums.ClientStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.persistence.Id;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "business_client_details")
public class BusinessClient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Company name is mandatory to enter")
    @NotBlank(message = "Company name is mandatory to enter")
    private String companyName;

    @NotNull(message = "Email is mandatory to enter")
    @NotBlank(message = "Account number is mandatory to enter")
    @Email(message = "Email format incorrect")
    private String email;

    @Enumerated(EnumType.STRING)
    private ClientStatus clientStatus;

    @Embedded
    private Address address;

//    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "assigned_to")
    private Users assignedTo;

    @NotNull(message = "Account number is mandatory to enter")
    @Column(nullable = false, unique = true)
    private String accountNumber;

    private String ifsc;

    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private boolean isPaymentDone = false;
    private boolean isDocumentVerified = false;



    @NotNull(message = "Business volume is mandatory to enter")
    private String businessVolume;

    @NotNull(message = "Business turnover is mandatory to enter")
    private String businessTurnover;


//    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "clients_login_credentials_id")
    @JsonManagedReference
    private Client client;


    public @NotNull(message = "Business turnover is mandatory to enter") String getBusinessTurnover() {
        return businessTurnover;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }



    public ClientStatus getClientStatus() {
        return clientStatus;
    }

    public void setClientStatus(ClientStatus clientStatus) {
        this.clientStatus = clientStatus;
    }





    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }


    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getIfsc() {
        return ifsc;
    }

    public void setIfsc(String ifsc) {
        this.ifsc = ifsc;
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

    public boolean isPaymentDone() {
        return isPaymentDone;
    }

    public void setPaymentDone(boolean paymentDone) {
        isPaymentDone = paymentDone;
    }

    public boolean isDocumentVerified() {
        return isDocumentVerified;
    }

    public void setDocumentVerified(boolean documentVerified) {
        isDocumentVerified = documentVerified;
    }

    public String getBusinessVolume() {
        return businessVolume;
    }

    public void setBusinessVolume(String businessVolume) {
        this.businessVolume = businessVolume;
    }

    public void setBusinessTurnover(String businessTurnover) {
        this.businessTurnover = businessTurnover;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Users getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Users assignedTo) {
        this.assignedTo = assignedTo;
    }
}

//jghnbn