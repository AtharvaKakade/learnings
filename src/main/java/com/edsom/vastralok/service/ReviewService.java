package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.ReviewDTO;
import com.edsom.vastralok.entity.Product;
import com.edsom.vastralok.entity.Review;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.mapper.ReviewMapper;
import com.edsom.vastralok.repository.OrderItemRepo;
import com.edsom.vastralok.repository.ProductRepository;
import com.edsom.vastralok.repository.ReviewRepository;
import com.edsom.vastralok.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewService {

    @Autowired
    ReviewRepository reviewRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    OrderItemRepo orderItemRepo;

    @Autowired
    ReviewMapper reviewMapper;

    public ApiResponse<?> addReview(String email, ReviewDTO reviewData) {

        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("USER not found with this email"));
        Review review1 = reviewRepository.findByUserIdAndProductProductId(user.getId(), reviewData.getProductId());
        if (review1 != null) {
            return new ApiResponse<>(false, "already added review, you can edit one", null);
        }
        if (orderItemRepo.hasUserPurchasedProduct(user.getId(), reviewData.getProductId())) {
            Product product = productRepository.findById(reviewData.getProductId()).orElse(null);
            if (product == null) {
                return new ApiResponse<>(false, "Product does not exist", null);
            }
            Review review = new Review();
            review.setReviewId(reviewData.getReviewId());
            review.setComment(reviewData.getComment());
            review.setRating(reviewData.getRating());
            review.setUser(user);
            review.setProduct(product);
            reviewRepository.save(review);
//            Product product = productRepository.findById(productId).orElseThrow();
//            ReviewDTO reviewDTO;
//            reviewData.setUser(user);
//            reviewData.setProduct(product);
//
////            ReviewDTO reviewDTO = reviewMapper.toDTO(review);
//            reviewDTO.setUserName(user.getFirstName() + " " + user.getLastName());
//            Review review = reviewRepository.save(reviewData);
            return new ApiResponse<>(true, "Review Added:", null);
        }
        return new ApiResponse<>(false, "You have to purchase first to review the product", null);
    }

    public ApiResponse<?> getReviewsByProduct(Integer pageSize, Integer pageNumber, Long productId) {

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<Review> reviews=reviewRepository.findByProductProductIdOrderByCreatedAtDesc(pageable,productId);
        if(reviews.isEmpty()){
            return new ApiResponse<>(false,"NO review for the product",null);
        }
        List<ReviewDTO> dtoList = new ArrayList<>();
        for (Review review : reviews.getContent()) {
            ReviewDTO dto = new ReviewDTO();
            dto.setReviewId(review.getReviewId());
            dto.setComment(review.getComment());
            dto.setRating(review.getRating());
            dto.setCreatedAt(review.getCreatedAt());
            dto.setUserName(review.getUser().getUsername()); // assuming `getUser()` exists
            dto.setProductId(review.getProduct().getProductId());
            dtoList.add(dto);
        }
//        System.out.println();

        return new ApiResponse<>(true,"reviews",dtoList);
    }

    public ApiResponse<?> getReviewsByUser(int pageSize, int pageNo, Long userId) {
        if (!reviewRepository.existsById(userId)) return new ApiResponse<>(false, "No reviews found by user:", null);
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        Page<Review> reviews = reviewRepository.findByUserId(pageable, userId);
        List<ReviewDTO> reviewDTO = reviewMapper.toDTOList(reviews.getContent());
        Map<String, Object> response = new HashMap<>();
        response.put("data", reviewDTO);
        response.put("totalElements", reviews.getTotalElements());
        response.put("hasNext", reviews.hasNext());
        return new ApiResponse<>(true, "Reviews by user:", response);// Convert List<Review> to List<ReviewDTO>
    }


//    public List<Review> getReviewsByUser(Integer pageSize, Integer pageNumber,Long userId) {
//        Pageable pageable = PageRequest.of(pageNumber,pageSize);
//        Page<Review> reviews = reviewRepository.findByUserId(pageable,userId);
//        return reviews.getContent();
//    }

    public ApiResponse<?> deleteReview(String email,Long reviewId) {
        User user = userRepository.findByEmail(email).orElse(null);
        if(user == null) return new ApiResponse<>(false, "User doesnt exists",null);

        Review review = reviewRepository.findByUserIdAndReviewId(user.getId(), reviewId);
        reviewRepository.delete(review);
        return new ApiResponse<>(true, "Review deleted successfully", null);

    }


    public ApiResponse<?> updateReview(String email,Long reviewId, ReviewDTO reviewDTO) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("USER not found with this email"));
        Review review = reviewRepository.findByUserIdAndReviewId(user.getId(), reviewId);
        System.out.println("review bhetla");

        if (review == null) return new ApiResponse<>(false,"review doesnt exists",null);
//        Review review1 = reviewRepository.findById(review.getReviewId()).orElseThrow(() -> new RuntimeException("no review Exists"));
//        review1.setComment(review.getComment());
//        review1.setRating(review.getRating());
//            reviewRepository.save(review1);
//            ReviewDTO reviewDTO = reviewMapper.toDTO(review1);
        review.setComment(reviewDTO.getComment());
        review.setRating(reviewDTO.getRating());
        reviewRepository.save(review);
        return new ApiResponse<>(true, "Review Updated", null);

//        return new ApiResponse<>(false,"No review found with this reviewID",null);
}

}
