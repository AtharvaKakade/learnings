package com.fusion.Dtos;

import com.fusion.Entity.Client;
import jakarta.persistence.OneToMany;
import org.springframework.web.multipart.MultipartFile;

public class KYCUploadDTO {


    private Long userId;

    private MultipartFile poi;
    private MultipartFile poa;
    private MultipartFile pan;
    private MultipartFile photo;
    private MultipartFile bankDetails;
    private MultipartFile employmentProof;
    private MultipartFile signature;
    private MultipartFile trc;
    private MultipartFile[] additionalDocs;

    public KYCUploadDTO() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public MultipartFile getPoi() {
        return poi;
    }

    public void setPoi(MultipartFile poi) {
        this.poi = poi;
    }

    public MultipartFile getPoa() {
        return poa;
    }

    public void setPoa(MultipartFile poa) {
        this.poa = poa;
    }

    public MultipartFile getPan() {
        return pan;
    }

    public void setPan(MultipartFile pan) {
        this.pan = pan;
    }

    public MultipartFile getPhoto() {
        return photo;
    }

    public void setPhoto(MultipartFile photo) {
        this.photo = photo;
    }

    public MultipartFile getBankDetails() {
        return bankDetails;
    }

    public void setBankDetails(MultipartFile bankDetails) {
        this.bankDetails = bankDetails;
    }

    public MultipartFile getEmploymentProof() {
        return employmentProof;
    }

    public void setEmploymentProof(MultipartFile employmentProof) {
        this.employmentProof = employmentProof;
    }

    public MultipartFile getSignature() {
        return signature;
    }

    public void setSignature(MultipartFile signature) {
        this.signature = signature;
    }

    public MultipartFile getTrc() {
        return trc;
    }

    public void setTrc(MultipartFile trc) {
        this.trc = trc;
    }

    public MultipartFile[] getAdditionalDocs() {
        return additionalDocs;
    }

    public void setAdditionalDocs(MultipartFile[] additionalDocs) {
        this.additionalDocs = additionalDocs;
    }
}
