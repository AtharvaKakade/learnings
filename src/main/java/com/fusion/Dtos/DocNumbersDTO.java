package com.fusion.Dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DocNumbersDTO {

//    private String mobileNumber;

    @NotBlank(message = "Company Name is mandatory")
    @NotNull(message = "Company Name is mandatory")
    private String companyName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email ID_HEAD is mandatory to enter")
    private String email;

    @NotNull(message = "Business volume is mandatory to enter")
    private String businessVolume;

    @NotNull(message = "Business turnover is mandatory to enter")
    private String businessTurnover;

    private String accountNumber;
    private String ifsc;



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

    private String moaNumber;

    private String aoaNumber;

    private String gstCertificateNumber;

    private String officeAddressProofNumber;

    private String boardResolutionNumber;

    private String signatoryIdProofNumber;

    private String signatoryAddressProofNumber;

    private String bankAccountDetailsNumber;

    private String businessModelNumber;

    private String incorporationCertificateNumber;

    private String panNumber;

    private String proprietorPanNumber;
    private String proprietorIdProofNumber;
    private String businessAddressProofNumber;
    private String bankAccountProofNumber;
    private String msmeCertificateNumber;
    private String websiteOrAppDetailsNumber;
    private String udyamNumber;
    private String shopCertificateNumber;
//partnership
    private String partnershipDeedNumber;
    private String firmPanCardNumber;
    private String firmAddressProofNumber;
    private String registrationCertificateNumber;
    private String authorizationLetterNumber;

//    llp

    private String llpAgreementNumber;
    private String llpPanCardNumber;
    private String registeredOfficeAddressProofNumber;


    private String trustCertificateNumber;

    private String fcraCertificateNumber;

    private String bylawsNumber;
    private String jointVentureNumber;

    private String cinNumber;

    // Getters and Setters


    public @NotBlank(message = "Company Name is mandatory") @NotNull(message = "Company Name is mandatory") String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(@NotBlank(message = "Company Name is mandatory") @NotNull(message = "Company Name is mandatory") String companyName) {
        this.companyName = companyName;
    }

    public @Email(message = "Invalid email format") @NotBlank(message = "Email ID_HEAD is mandatory to enter") String getEmail() {
        return email;
    }

    public void setEmail(@Email(message = "Invalid email format") @NotBlank(message = "Email ID_HEAD is mandatory to enter") String email) {
        this.email = email;
    }

    public @NotNull(message = "Business volume is mandatory to enter") String getBusinessVolume() {
        return businessVolume;
    }

    public void setBusinessVolume(@NotNull(message = "Business volume is mandatory to enter") String businessVolume) {
        this.businessVolume = businessVolume;
    }

    public @NotNull(message = "Business turnover is mandatory to enter") String getBusinessTurnover() {
        return businessTurnover;
    }

    public void setBusinessTurnover(@NotNull(message = "Business turnover is mandatory to enter") String businessTurnover) {
        this.businessTurnover = businessTurnover;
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

    public String getLlpAgreementNumber() {
        return llpAgreementNumber;
    }

    public void setLlpAgreementNumber(String llpAgreementNumber) {
        this.llpAgreementNumber = llpAgreementNumber;
    }

    public String getLlpPanCardNumber() {
        return llpPanCardNumber;
    }

    public void setLlpPanCardNumber(String llpPanCardNumber) {
        this.llpPanCardNumber = llpPanCardNumber;
    }

    public String getRegisteredOfficeAddressProofNumber() {
        return registeredOfficeAddressProofNumber;
    }

    public void setRegisteredOfficeAddressProofNumber(String registeredOfficeAddressProofNumber) {
        this.registeredOfficeAddressProofNumber = registeredOfficeAddressProofNumber;
    }

    public String getPartnershipDeedNumber() {
        return partnershipDeedNumber;
    }

    public void setPartnershipDeedNumber(String partnershipDeedNumber) {
        this.partnershipDeedNumber = partnershipDeedNumber;
    }

    public String getFirmPanCardNumber() {
        return firmPanCardNumber;
    }

    public void setFirmPanCardNumber(String firmPanCardNumber) {
        this.firmPanCardNumber = firmPanCardNumber;
    }

    public String getFirmAddressProofNumber() {
        return firmAddressProofNumber;
    }

    public void setFirmAddressProofNumber(String firmAddressProofNumber) {
        this.firmAddressProofNumber = firmAddressProofNumber;
    }


    public String getAuthorizationLetterNumber() {
        return authorizationLetterNumber;
    }

    public void setAuthorizationLetterNumber(String authorizationLetterNumber) {
        this.authorizationLetterNumber = authorizationLetterNumber;
    }

    public String getShopCertificateNumber() {
        return shopCertificateNumber;
    }

    public void setShopCertificateNumber(String shopCertificateNumber) {
        this.shopCertificateNumber = shopCertificateNumber;
    }

    public String getUdyamNumber() {
        return udyamNumber;
    }

    public void setUdyamNumber(String udyamNumber) {
        this.udyamNumber = udyamNumber;
    }

    public String getProprietorPanNumber() {
        return proprietorPanNumber;
    }

    public void setProprietorPanNumber(String proprietorPanNumber) {
        this.proprietorPanNumber = proprietorPanNumber;
    }

    public String getProprietorIdProofNumber() {
        return proprietorIdProofNumber;
    }

    public void setProprietorIdProofNumber(String proprietorIdProofNumber) {
        this.proprietorIdProofNumber = proprietorIdProofNumber;
    }

    public String getBusinessAddressProofNumber() {
        return businessAddressProofNumber;
    }

    public void setBusinessAddressProofNumber(String businessAddressProofNumber) {
        this.businessAddressProofNumber = businessAddressProofNumber;
    }

    public String getBankAccountProofNumber() {
        return bankAccountProofNumber;
    }

    public void setBankAccountProofNumber(String bankAccountProofNumber) {
        this.bankAccountProofNumber = bankAccountProofNumber;
    }

    public String getMsmeCertificateNumber() {
        return msmeCertificateNumber;
    }

    public void setMsmeCertificateNumber(String msmeCertificateNumber) {
        this.msmeCertificateNumber = msmeCertificateNumber;
    }

    public String getWebsiteOrAppDetailsNumber() {
        return websiteOrAppDetailsNumber;
    }

    public void setWebsiteOrAppDetailsNumber(String websiteOrAppDetailsNumber) {
        this.websiteOrAppDetailsNumber = websiteOrAppDetailsNumber;
    }

    public String getMoaNumber() {
        return moaNumber;
    }

    public void setMoaNumber(String moaNumber) {
        this.moaNumber = moaNumber;
    }

    public String getAoaNumber() {
        return aoaNumber;
    }

    public void setAoaNumber(String aoaNumber) {
        this.aoaNumber = aoaNumber;
    }

    public String getGstCertificateNumber() {
        return gstCertificateNumber;
    }

    public void setGstCertificateNumber(String gstCertificateNumber) {
        this.gstCertificateNumber = gstCertificateNumber;
    }

    public String getOfficeAddressProofNumber() {
        return officeAddressProofNumber;
    }

    public void setOfficeAddressProofNumber(String officeAddressProofNumber) {
        this.officeAddressProofNumber = officeAddressProofNumber;
    }

    public String getBoardResolutionNumber() {
        return boardResolutionNumber;
    }

    public void setBoardResolutionNumber(String boardResolutionNumber) {
        this.boardResolutionNumber = boardResolutionNumber;
    }

    public String getSignatoryIdProofNumber() {
        return signatoryIdProofNumber;
    }

    public void setSignatoryIdProofNumber(String signatoryIdProofNumber) {
        this.signatoryIdProofNumber = signatoryIdProofNumber;
    }

    public String getSignatoryAddressProofNumber() {
        return signatoryAddressProofNumber;
    }

    public void setSignatoryAddressProofNumber(String signatoryAddressProofNumber) {
        this.signatoryAddressProofNumber = signatoryAddressProofNumber;
    }

    public String getBankAccountDetailsNumber() {
        return bankAccountDetailsNumber;
    }

    public void setBankAccountDetailsNumber(String bankAccountDetailsNumber) {
        this.bankAccountDetailsNumber = bankAccountDetailsNumber;
    }

    public String getBusinessModelNumber() {
        return businessModelNumber;
    }

    public void setBusinessModelNumber(String businessModelNumber) {
        this.businessModelNumber = businessModelNumber;
    }

    public String getIncorporationCertificateNumber() {
        return incorporationCertificateNumber;
    }

    public void setIncorporationCertificateNumber(String incorporationCertificateNumber) {
        this.incorporationCertificateNumber = incorporationCertificateNumber;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public String getTrustCertificateNumber() {
        return trustCertificateNumber;
    }

    public void setTrustCertificateNumber(String trustCertificateNumber) {
        this.trustCertificateNumber = trustCertificateNumber;
    }

    public String getRegistrationCertificateNumber() {
        return registrationCertificateNumber;
    }

    public void setRegistrationCertificateNumber(String registrationCertificateNumber) {
        this.registrationCertificateNumber = registrationCertificateNumber;
    }

    public String getFcraCertificateNumber() {
        return fcraCertificateNumber;
    }

    public void setFcraCertificateNumber(String fcraCertificateNumber) {
        this.fcraCertificateNumber = fcraCertificateNumber;
    }

    public String getBylawsNumber() {
        return bylawsNumber;
    }

    public void setBylawsNumber(String bylawsNumber) {
        this.bylawsNumber = bylawsNumber;
    }

    public String getJointVentureNumber() {
        return jointVentureNumber;
    }

    public void setJointVentureNumber(String jointVentureNumber) {
        this.jointVentureNumber = jointVentureNumber;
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

    public String getCinNumber() {
        return cinNumber;
    }

    public void setCinNumber(String cinNumber) {
        this.cinNumber = cinNumber;
    }
}
