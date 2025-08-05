package com.fusion.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fusion.enums.ClientStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "individual_client_details")
public class IndividualClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "First name is mandatory")
    @NotBlank(message = "First name is mandatory")
    private String firstName;

    @NotNull(message = "Middle name is mandatory")
    @NotBlank(message = "Middle name is mandatory")
    private String middleName;

    @NotNull
    @NotBlank(message = "Last name is mandatory")
    private String lastName;

    @NotBlank(message = "Email is mandatory")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "DOB is mandatory")
    private String dob;

    @Enumerated(EnumType.STRING)
    private ClientStatus clientStatus;

    @NotBlank(message = "Aadhar is mandatory to enter")
    @Column(unique = true)
    private String aadhar;

    private String utilityBill;

    @NotBlank(message = "Account number is mandatory to enter")
    @Column(nullable = false, unique = true)
    private String accountNumber;

    @NotNull(message = "IFSC is mandatory to enter")
    @NotBlank(message = "IFSC is mandatory to enter")
    private String ifsc;

    @NotBlank(message = "Pan is mandatory to enter")
    @Column(nullable = false, unique = true)
    private String pan;

    @Embedded
    private Address address;

//    @NotNull(message = "Business name is mandatory to enter")
//    @NotBlank(message = "Business name is mandatory to enter")
    private String businessName;

    @NotNull(message = "Business volume is mandatory to enter")
    @Column(nullable = false)
    private String businessVolume;

//    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "assigned_to")
    private Users assignedTo;

    private String businessTurnover;

    private boolean isPaymentDone = false;
    private boolean isDocumentVerified = false;

    @OneToOne
    @JoinColumn(name = "clients_login_credentials_id")
    @JsonManagedReference
    private Client client;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;


    //Getters and Setters

    public String getAadhar() {
        return aadhar;
    }

    public void setAadhar(String aadhar) {
        this.aadhar = aadhar;
    }

    public String getUtilityBill() {
        return utilityBill;
    }

    public void setUtilityBill(String utilityBill) {
        this.utilityBill = utilityBill;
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

    public IndividualClient() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public @NotNull String getFirstName() {
        return firstName;
    }

    public void setFirstName(@NotNull String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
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

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public @NotNull(message = "First name is mandatory") @NotBlank String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(@NotNull(message = "First name is mandatory") @NotBlank String middleName) {
        this.middleName = middleName;
    }

    public @NotNull @NotBlank String getDob() {
        return dob;
    }

    public void setDob(@NotNull @NotBlank String dob) {
        this.dob = dob;
    }

    public @NotNull(message = "Business volume is mandatory to enter") String getBusinessVolume() {
        return businessVolume;
    }

    public void setBusinessVolume(@NotNull(message = "Business volume is mandatory to enter") String businessVolume) {
        this.businessVolume = businessVolume;
    }

    public Users getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Users assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getBusinessTurnover() {
        return businessTurnover;
    }

    public void setBusinessTurnover(String businessTurnover) {
        this.businessTurnover = businessTurnover;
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

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }
}

