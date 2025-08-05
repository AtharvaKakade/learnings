package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.AddPVariantDto;
import com.edsom.vastralok.dto.AddProductDto;
import com.edsom.vastralok.dto.ProductFilterRequest;
import com.edsom.vastralok.enums.Section;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductService {
    ApiResponse<?> addProduct(AddProductDto dto);

    ApiResponse<?> addProductVariants(AddPVariantDto dto);

    ApiResponse<?> getSections();

    ApiResponse<?> getCategories(Section section);

    ApiResponse<?> getProducts(ProductFilterRequest productFilterRequest, int page, int pageSize);

    ApiResponse<?> saveImages(Long productId, List<MultipartFile> images);

    ApiResponse<?> getProductById(Long productId);

    ApiResponse<?> updateStock(String email, Long variant, int stock);
}
