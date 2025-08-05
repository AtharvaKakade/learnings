package com.fusion.Dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class AddBusinessDTO {

    @NotBlank(message = "Company Name is mandatory")
    @NotNull(message = "Company Name is mandatory")
    private String companyName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email ID_HEAD is mandatory to enter")
    private String email;

    @NotBlank(message = "Designation is mandatory to enter")
    private String Designation;

    @NotBlank(message = "Agreement number is mandatory to enter")
    private String agreementNum;

    @NotBlank(message = "Aadhar is mandatory")
    @Pattern(regexp = "^[2-9]{1}[0-9]{11}$", message = "Invalid Aadhaar number")
    private String aadhar;

    @NotBlank(message = "Company number is mandatory to enter")
    private String companyNumber;

    @NotBlank(message = "License Number is mandatory to enter")
    private String licenceNumber;

    @NotBlank(message = "Incorporation number is mandatory to enter")
    private String incorporationNumber;

    @NotBlank(message = "TRC Number is mandatory to enter")
    private String trcNumber;

    @NotBlank(message = "Account no is mandatory to enter")
    @Pattern(regexp = "^[0-9]{9,18}$", message = "Bank account number must be between 9 to 18 digits")
    private String accountNumber;

    @NotBlank(message = "IFSC Code is mandatory to enter")
    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format")
    private String ifsc;


    private String passport;
    private String voterid;
    private String drivingLicence;

    @Pattern(regexp = "^[A-Z]{1}[B]{1}[A-Z]{3}[0-9]{4}[A-Z]{1}$", message = "Invalid Business PAN number")
    private String pan;
    private String utilitybills;

    @NotNull(message = "Business volume is mandatory to enter")
    private String businessVolume;

    @NotNull(message = "Please provide a declaration")
    private String declaration;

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

    public String getPassport() {
        return passport;
    }

    public void setPassport(String passport) {
        this.passport = passport;
    }

    public String getVoterid() {
        return voterid;
    }

    public void setVoterid(String voterid) {
        this.voterid = voterid;
    }

    public String getDrivingLicence() {
        return drivingLicence;
    }

    public void setDrivingLicence(String drivingLicence) {
        this.drivingLicence = drivingLicence;
    }

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getUtilitybills() {
        return utilitybills;
    }

    public void setUtilitybills(String utilitybills) {
        this.utilitybills = utilitybills;
    }

    public String getAgreementNum() {
        return agreementNum;
    }

    public String getTrcNumber() {
        return trcNumber;
    }

    public void setTrcNumber(String trcNumber) {
        this.trcNumber = trcNumber;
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

    public void setAgreementNum(String agreementNum) {
        this.agreementNum = agreementNum;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }


    public String getCompanyNumber() {
        return companyNumber;
    }

    public void setCompanyNumber(String companyNumber) {
        this.companyNumber = companyNumber;
    }

    public String getLicenceNumber() {
        return licenceNumber;
    }

    public void setLicenceNumber(String licenceNumber) {
        this.licenceNumber = licenceNumber;
    }

    public String getIncorporationNumber() {
        return incorporationNumber;
    }

    public void setIncorporationNumber(String incorporationNumber) {
        this.incorporationNumber = incorporationNumber;
    }

    public AddBusinessDTO() {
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

    public String getDesignation() {
        return Designation;
    }

    public void setDesignation(String designation) {
        Designation = designation;
    }

    public String getDeclaration() {
        return declaration;
    }

    public void setDeclaration(String declaration) {
        this.declaration = declaration;
    }

    public @NotBlank(message = "Aadhar is mandatory") @Pattern(regexp = "^[2-9]{1}[0-9]{11}$", message = "Invalid Aadhaar number") String getAadhar() {
        return aadhar;
    }

    public void setAadhar(@NotBlank(message = "Aadhar is mandatory") @Pattern(regexp = "^[2-9]{1}[0-9]{11}$", message = "Invalid Aadhaar number") String aadhar) {
        this.aadhar = aadhar;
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

    public @NotNull(message = "Business volume is mandatory to enter") String getBusinessVolume() {
        return businessVolume;
    }

    public void setBusinessVolume(@NotNull(message = "Business volume is mandatory to enter") String businessVolume) {
        this.businessVolume = businessVolume;
    }
}
