package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {
    Page<Product> findAll(Specification<Product> allProducts, Pageable pageable);
//    Page<Product> findByCategory_CategoryId(Pageable paegable, Long categoryId);
//
//    Page<Product> findByCategory_CategoryName(Pageable pageable, String categoryName);
//
//    Page<Product> findByBrand_BrandId(Pageable pageable, Long brandId);
//
//    Page<Product> findByBrand_BrandName(Pageable pageable,String brandName);
//
//    List<Product> findByProductNameContainingIgnoreCaseOrProductDescriptionContainingIgnoreCase(String name, String desc);
//
//    Page<Product> findTop10ByOrderByProductIdDesc(Pageable pageable); // New arrivals
//
//    Page<Product> findTop10ByOrderByStockAsc(Pageable pageable); // Stub for top-selling
//
//    Page<Product> findByIsDiscountedTrue(Pageable pageable);
//
//    List<Product> findByCategory_CategoryIdAndProductIdNot(Long categoryId, Long productId);
//
//    List<Product> findByCategoryCategoryIdAndProductIdNot(Long categoryId, Long productId);
//
//
////    @Query("SELECT p from products p WHERE"+
////    "LOWER(p.product_name) LIKE LOWER(CONCAT('%', :keyword ,'%'))OR"+
////            "LOWER(p.product_name) LIKE LOWER(CONCAT('%', :keyword ,'%'))OR"+
////            "LOWER(p.product_description) LIKE LOWER(CONCAT('%', :keyword ,'%'))")
////    List<Product>searchProduct(String Keyword);
//@Query("SELECT p FROM Product p " +
//        "WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
//        "OR LOWER(p.productDescription) LIKE LOWER(CONCAT('%', :keyword, '%'))")
//Page<Product> searchProduct(Pageable pageable,@Param("keyword") String keyword);

//    String findProduct_ProductNameByProduct_ProductId(Long productId);

    @Query("SELECT p.productName FROM Product p WHERE p.productId = :productId")
    String findProductNameByProductId(@Param("productId") Long productId);


}
