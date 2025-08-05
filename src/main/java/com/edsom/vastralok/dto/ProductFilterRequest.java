package com.edsom.vastralok.dto;

import com.edsom.vastralok.enums.Section;
import com.edsom.vastralok.enums.Size;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class
ProductFilterRequest {
    @NotNull(message = "Section is required")
    private Section section; // Enum (Section)

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    private Long subCategoryId;
    private List<Long> brandIds;
    private List<Size> size; // Enum (Size)
    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    public Section getSection() {
        return section;
    }

    public void setSection(Section section) {
        this.section = section;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getSubCategoryId() {
        return subCategoryId;
    }

    public void setSubCategoryId(Long subCategoryId) {
        this.subCategoryId = subCategoryId;
    }

    public List<Long> getBrandIds() {
        return brandIds;
    }

    public void setBrandIds(List<Long> brandIds) {
        this.brandIds = brandIds;
    }

    public List<Size> getSize() {
        return size;
    }

    public void setSize(List<Size> size) {
        this.size = size;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    @Override
    public String toString() {
        return "ProductFilterRequest{" +
                "section=" + section +
                ", categoryId=" + categoryId +
                ", subCategoryId=" + subCategoryId +
                ", brandIds=" + brandIds +
                ", size=" + size +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                '}';
    }
}
