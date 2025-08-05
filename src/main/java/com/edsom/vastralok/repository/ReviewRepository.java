package com.edsom.vastralok.repository;


import com.edsom.vastralok.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review,Long> {
    Page<Review> findByProductProductId(Pageable pageable, Long productId);
    Page<Review> findByUserId(Pageable pageable,Long userId);
    Review findByUserIdAndProductProductId(Long userId, Long productId);
    Review findByUserIdAndReviewId(Long userId, Long reviewId);
    Page<Review> findByProductProductIdOrderByCreatedAtDesc(Pageable pageable, Long productId);


}
