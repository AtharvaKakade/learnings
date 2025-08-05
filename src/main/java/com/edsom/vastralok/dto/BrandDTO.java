package com.edsom.vastralok.dto;

import jakarta.validation.constraints.NotNull;

public class BrandDTO {
    @NotNull
    private String brandName;
    @NotNull
    private String description;


    public BrandDTO() {

    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }
}
