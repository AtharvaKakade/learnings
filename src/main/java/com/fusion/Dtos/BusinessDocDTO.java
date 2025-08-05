package com.fusion.Dtos;

import com.fusion.Entity.BankDetailsEmd;
import com.fusion.enums.*;
import jakarta.persistence.Embedded;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public class BusinessDocDTO {
    private String incorporationNumber;
    @Enumerated(EnumType.STRING)
    private Licenses licenses;
    private String licenceNumber;
    @Enumerated(EnumType.STRING)
    private CompanyId company;
    private String companyNumber;
    @Enumerated(EnumType.STRING)
    private BankDetails bankDetails;
    @Embedded
    private BankDetailsEmd bankDetailsEmd;
    @Enumerated(EnumType.STRING)
    private POI poiType;
    private String poiNumber;
    @Enumerated(EnumType.STRING)
    private POA poaType;
    private String address;
    @Enumerated(EnumType.STRING)
    private ContractualAgrement contractualAgrement;

    private String agreementNum;
    private String trcNumber;

    private String businessVolume;



    public BusinessDocDTO() {
    }


    public String getIncorporationNumber() {
        return incorporationNumber;
    }

    public void setIncorporationNumber(String incorporationNumber) {
        this.incorporationNumber = incorporationNumber;
    }

    public Licenses getLicenses() {
        return licenses;
    }

    public void setLicenses(Licenses licenses) {
        this.licenses = licenses;
    }

    public String getLicenceNumber() {
        return licenceNumber;
    }

    public void setLicenceNumber(String licenceNumber) {
        this.licenceNumber = licenceNumber;
    }

    public CompanyId getCompany() {
        return company;
    }

    public void setCompany(CompanyId company) {
        this.company = company;
    }

    public String getCompanyNumber() {
        return companyNumber;
    }

    public void setCompanyNumber(String companyNumber) {
        this.companyNumber = companyNumber;
    }

    public BankDetails getBankDetails() {
        return bankDetails;
    }

    public void setBankDetails(BankDetails bankDetails) {
        this.bankDetails = bankDetails;
    }

    public BankDetailsEmd getBankDetailsEmd() {
        return bankDetailsEmd;
    }

    public void setBankDetailsEmd(BankDetailsEmd bankDetailsEmd) {
        this.bankDetailsEmd = bankDetailsEmd;
    }

    public POI getPoiType() {
        return poiType;
    }

    public void setPoiType(POI poiType) {
        this.poiType = poiType;
    }

    public String getPoiNumber() {
        return poiNumber;
    }

    public void setPoiNumber(String poiNumber) {
        this.poiNumber = poiNumber;
    }

    public POA getPoaType() {
        return poaType;
    }

    public void setPoaType(POA poaType) {
        this.poaType = poaType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public ContractualAgrement getContractualAgrement() {
        return contractualAgrement;
    }

    public void setContractualAgrement(ContractualAgrement contractualAgrement) {
        this.contractualAgrement = contractualAgrement;
    }

    public String getAgreementNum() {
        return agreementNum;
    }

    public void setAgreementNum(String agreementNum) {
        this.agreementNum = agreementNum;
    }

    public String getTrcNumber() {
        return trcNumber;
    }

    public void setTrcNumber(String trcNumber) {
        this.trcNumber = trcNumber;
    }
    public String getBusinessVolume() {
        return businessVolume;
    }

    public void setBusinessVolume(String businessVolume) {
        this.businessVolume = businessVolume;
    }
}
