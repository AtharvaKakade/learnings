package com.fusion.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fusion.enums.DocumentStatus;
import com.fusion.enums.EDProducts;
import com.fusion.enums.IDStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
public class ProductsInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @JsonIgnore
    @ManyToOne()
    @JoinColumn(name = "individual_client_details_id")
    private IndividualClient individualClient;

//    @JsonIgnore
    @ManyToOne()
    @JoinColumn(name = "business_client_details_id")
    private BusinessClient businessClient;

    @Enumerated(EnumType.STRING)
    private EDProducts productType;

    private String userId;
//    private String servicesID;

    @Enumerated(EnumType.STRING)
    private IDStatus idStatus;

    private String comment;

    @JsonIgnore
    @ManyToOne
    private Users createdBy;

    @ManyToOne
    @JoinColumn(name = "assigned_to")
    private Users assignedTo;

    @JsonIgnore
    @CreationTimestamp
    private LocalDateTime createdAt;

//    @JsonIgnore
    @UpdateTimestamp
    private LocalDateTime updatedAt;



    public ProductsInfo() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public IndividualClient getIndividualClient() {
        return individualClient;
    }

    public void setIndividualClient(IndividualClient individualClient) {
        this.individualClient = individualClient;
    }

    public BusinessClient getBusinessClient() {
        return businessClient;
    }

    public void setBusinessClient(BusinessClient businessClient) {
        this.businessClient = businessClient;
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

    public Users getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Users createdBy) {
        this.createdBy = createdBy;
    }

    public Users getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Users assignedTo) {
        this.assignedTo = assignedTo;
    }
}
