package com.edsom.vastralok.entity;

import com.edsom.vastralok.dto.ProductFilterRequest;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {
    public static Specification<Product> getProducts(ProductFilterRequest filterRequest) {
        return (root, query, builder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Join with variants table
            Join<Object, Object> variantJoin = root.join("variants", JoinType.INNER);

            // Mandatory Filters
            predicates.add(builder.equal(variantJoin.get("section"), filterRequest.getSection())); // Section in Variant
            predicates.add(builder.equal(root.get("category").get("categoryId"), filterRequest.getCategoryId())); // Category in Product

            // Optional Filters
            if (filterRequest.getSubCategoryId() != null) {
                predicates.add(builder.equal(root.get("subCategoryd").get("subCategoryId"), filterRequest.getSubCategoryId()));
            }

            if (filterRequest.getBrandIds() != null && !filterRequest.getBrandIds().isEmpty()) {
                predicates.add(root.get("brand").get("brandId").in(filterRequest.getBrandIds()));
            }

            if (filterRequest.getSize() != null && !filterRequest.getSize().isEmpty()) {
                predicates.add(variantJoin.get("size").in(filterRequest.getSize()));
            }

            if (filterRequest.getMinPrice() != null && filterRequest.getMaxPrice() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("productPrice"), filterRequest.getMinPrice()));
                predicates.add(builder.lessThanOrEqualTo(root.get("productPrice"), filterRequest.getMaxPrice()));
            }

            // Check for stock > 0 in variants
            predicates.add(builder.greaterThan(variantJoin.get("stock"), 0));

            // Avoid duplicate Products (because JOIN can create duplicates)
            assert query != null;
            query.distinct(true);

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
