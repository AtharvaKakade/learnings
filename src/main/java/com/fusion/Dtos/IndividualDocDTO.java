package com.fusion.Dtos;


import com.fusion.enums.BankDetails;
import com.fusion.enums.EmploymentProof;
import com.fusion.enums.POA;
import com.fusion.enums.POI;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IndividualDocDTO {

    @NotBlank
    @NotNull
    private String firstName;

    private String lastName;

    @Email
    @NotBlank
    private String email;
    @Enumerated(EnumType.STRING)
    private POI poiType;
    private String poiID;
    @Enumerated(EnumType.STRING)
    private POA poaType;
    private String poaID;
    private String panNumber;
    @Enumerated(EnumType.STRING)
    private BankDetails bankDetailsType;
    private String bankDetailsId;
    @Enumerated(EnumType.STRING)
    private EmploymentProof proofType;

    public IndividualDocDTO() {
    }

    public POI getPoiType() {
        return poiType;
    }

    public String getPoiID() {
        return poiID;
    }

    public void setPoiID(String poiID) {
        this.poiID = poiID;
    }

    public void setPoiType(POI poiType) {
        this.poiType = poiType;
    }

    public POA getPoaType() {
        return poaType;
    }

    public void setPoaType(POA poaType) {
        this.poaType = poaType;
    }

    public String getPoaID() {
        return poaID;
    }

    public void setPoaID(String poaID) {
        this.poaID = poaID;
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
}
