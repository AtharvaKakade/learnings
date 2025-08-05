package com.fusion.Dtos;

import com.fusion.enums.EDProducts;
import com.fusion.enums.IDStatus;

public class ProductInfoDTO {
    private Long id;
    private EDProducts productType;
    private String userId;
    private IDStatus idStatus;
    private String comment;


    private String createdBy;
    private String assignedTo;

    public ProductInfoDTO() {
    }

    public ProductInfoDTO(Long id, EDProducts productType, String userId, IDStatus idStatus, String comment, String createdBy, String assignedTo) {
        this.id = id;
        this.productType = productType;
        this.userId = userId;
        this.idStatus = idStatus;
        this.comment = comment;
        this.createdBy = createdBy;
        this.assignedTo = assignedTo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EDProducts getProductType() {
        return productType;
    }

    public void setProductType(EDProducts productType) {
        this.productType = productType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public IDStatus getIdStatus() {
        return idStatus;
    }

    public void setIdStatus(IDStatus idStatus) {
        this.idStatus = idStatus;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }
}
