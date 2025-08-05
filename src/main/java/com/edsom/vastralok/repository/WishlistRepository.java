package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Product;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.entity.WishList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<WishList, Long> {

    Optional<WishList> findByUserId(Long userId);

    Optional<WishList> findByUser(User user);

//    Page<WishList> findByWishListId(Long Id);
@Query("SELECT p FROM WishList w JOIN w.productList p WHERE w.id = :wishlistId")
Page<Product> findProductsByWishListId(@Param("wishlistId") Long wishlistId, Pageable pageable);
}
