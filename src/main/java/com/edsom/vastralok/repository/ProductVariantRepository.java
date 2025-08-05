package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Product;
import com.edsom.vastralok.entity.ProductVariant;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.enums.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant,Long> {
    ProductVariant findByProductAndSize(Product product, Size size);
    ProductVariant findByVariantIdAndProduct_Brand_User_Email(Long variantId, String email);
}
