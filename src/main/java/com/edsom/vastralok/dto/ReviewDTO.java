package com.edsom.vastralok.dto;

import com.edsom.vastralok.entity.Review;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class ReviewDTO {

    private Long reviewId;
    @NotNull
    @NotBlank
    private String comment;
    @NotNull
    @Min(value = 0, message = "Min should be zero")
    @Max(value = 5, message = "Max should be 5")
    private Integer rating;
    private LocalDateTime createdAt;
    private String userName;
    @NotNull
    private Long productId;

    public ReviewDTO() {
    }

    public ReviewDTO(Long reviewId, String comment, Integer rating, LocalDateTime createdAt, String userName, Long productId) {
        this.reviewId = reviewId;
        this.comment = comment;
        this.rating = rating;
        this.createdAt = createdAt;
        this.userName = userName;
        this.productId = productId;
    }




    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}
