package com.edsom.vastralok.dto;

import com.edsom.vastralok.entity.Category;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;

public class SubCategoryDTO {

    @NotNull
    private String subCategoryName;

    @NotNull(message = "Category id cannot be null/blank")
    private Long categoryId;

    public SubCategoryDTO() {
    }

    public String getSubCategoryName() {
        return subCategoryName;
    }

    public void setSubCategoryName(String subCategoryName) {
        this.subCategoryName = subCategoryName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
