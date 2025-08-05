package com.edsom.vastralok.dto;

import com.edsom.vastralok.enums.Section;
import com.edsom.vastralok.enums.Size;
import jakarta.validation.constraints.NotNull;

public class AddPVariantDto {
    @NotNull
    private Size size;
    @NotNull
    private Section section;
    @NotNull
    private Integer stock;
    @NotNull
    private Long productId;

    public Size getSize() {
        return size;
    }

    public Section getSection() {
        return section;
    }

    public Integer getStock() {
        return stock;
    }

    public Long getProductId() {
        return productId;
    }
}
