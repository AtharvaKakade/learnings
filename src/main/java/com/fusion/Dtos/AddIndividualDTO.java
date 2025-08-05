package com.fusion.Dtos;

import com.fusion.Entity.Address;
import com.fusion.enums.BankDetails;
import com.fusion.enums.EmploymentProof;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class AddIndividualDTO {

    @NotNull(message = "First name is mandatory to enter")
    @NotBlank(message = "First name is mandatory to enter")
    private String firstName;

    @NotNull(message = "Middle name is mandatory")
    @NotBlank(message = "Middle name is mandatory to enter")
    private String middleName;

    @NotNull(message = "Last name is mandatory")
    @NotBlank(message = "Last name is mandatory to enter")
    private String lastName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email ID_HEAD is mandatory to enter")
    private String email;

//    @NotBlank(message = "Phone is mandatory to enter")
//    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian mobile number")
//    private String phone;

    @NotBlank(message = "Aadhar is mandatory to enter")
    @Pattern(regexp = "^[2-9]{1}[0-9]{11}$", message = "Invalid Aadhaar number")
    private String aadhar;

    @NotBlank
    private String utilityBill;

    @NotBlank
    @Pattern(regexp = "^[0-9]{9,18}$", message = "Bank account number must be between 9 to 18 digits")
    private String accountNumber;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format")
    private String ifsc;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = "Invalid PAN number")
    private String panNumber;
    @NotNull(message = "Please provide a declaration")
    private String declaration;
    @NotNull(message = "Bank details type is necessary")
    private BankDetails bankDetailsType;
    private String bankDetailsId;
    @NotNull(message = "Employeement Proof is necessary")
    private EmploymentProof proofType;

//    @NotBlank(message = "DOB is mandatory")
    @NotBlank(message = "DOB is mandatory")
    private String dob;

    @NotNull(message = "Company name is mandatory to enter")
    @NotBlank(message = "Company name is mandatory to enter")
    private String companyName;

    @NotNull(message = "Business volume is mandatory to enter")
    private String businessVolume;

    private String businessTurnover;

    // Address
    @NotBlank
    @NotNull
    private String address;
    @NotNull
    @NotBlank
    private String city;
    @NotNull
    @NotBlank
    private String state;
    @NotNull
    @NotBlank
    private String district;
    @NotNull
    @NotBlank
    private String pincode;
    @NotNull
    @NotBlank
    private String country;

    public AddIndividualDTO() {
    }


    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public BankDetails getBankDetailsType() {
        return bankDetailsType;
    }

    public void setBankDetailsType(BankDetails bankDetailsType) {
        this.bankDetailsType = bankDetailsType;
    }

    public String getBankDetailsId() {
        return bankDetailsId;
    }

    public void setBankDetailsId(String bankDetailsId) {
        this.bankDetailsId = bankDetailsId;
    }

    public EmploymentProof getProofType() {
        return proofType;
    }

    public void setProofType(EmploymentProof proofType) {
        this.proofType = proofType;
    }

    public @NotBlank @NotNull String getFirstName() {
        return firstName;
    }

    public void setFirstName(@NotBlank @NotNull String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public @Email @NotBlank String getEmail() {
        return email;
    }

    public void setEmail(@Email @NotBlank String email) {
        this.email = email;
    }


    public String getBusinessTurnover() {
        return businessTurnover;
    }

    public void setBusinessTurnover(String businessTurnover) {
        this.businessTurnover = businessTurnover;
    }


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

    public String getDeclaration() {
        return declaration;
    }

    public void setDeclaration(String declaration) {
        this.declaration = declaration;
    }

    public @NotNull(message = "Middle name is mandatory") @NotBlank(message = "Middle name is mandatory to enter") String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(@NotNull(message = "Middle name is mandatory") @NotBlank(message = "Middle name is mandatory to enter") String middleName) {
        this.middleName = middleName;
    }

    public @NotBlank @NotNull String getAddress() {
        return address;
    }

    public void setAddress(@NotBlank @NotNull String address) {
        this.address = address;
    }

    public @NotNull @NotBlank String getCity() {
        return city;
    }

    public void setCity(@NotNull @NotBlank String city) {
        this.city = city;
    }

    public @NotNull @NotBlank String getState() {
        return state;
    }

    public void setState(@NotNull @NotBlank String state) {
        this.state = state;
    }

    public @NotNull @NotBlank String getDistrict() {
        return district;
    }

    public void setDistrict(@NotNull @NotBlank String district) {
        this.district = district;
    }

    public @NotNull @NotBlank String getPincode() {
        return pincode;
    }

    public void setPincode(@NotNull @NotBlank String pincode) {
        this.pincode = pincode;
    }

    public @NotNull @NotBlank String getCountry() {
        return country;
    }

    public void setCountry(@NotNull @NotBlank String country) {
        this.country = country;
    }

    public @NotBlank(message = "DOB is mandatory") @NotBlank(message = "DOB is mandatory") String getDob() {
        return dob;
    }

    public void setDob(@NotBlank(message = "DOB is mandatory") @NotBlank(message = "DOB is mandatory") String dob) {
        this.dob = dob;
    }

    public @NotNull(message = "Company name is mandatory to enter") @NotBlank(message = "Company name is mandatory to enter") String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(@NotNull(message = "Company name is mandatory to enter") @NotBlank(message = "Company name is mandatory to enter") String companyName) {
        this.companyName = companyName;
    }

    public @NotNull(message = "Business volume is mandatory to enter") String getBusinessVolume() {
        return businessVolume;
    }

    public void setBusinessVolume(@NotNull(message = "Business volume is mandatory to enter") String businessVolume) {
        this.businessVolume = businessVolume;
    }
}