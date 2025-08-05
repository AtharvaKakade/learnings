package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.entity.Product;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.entity.WishList;
import com.edsom.vastralok.repository.CartItemRepository;
import com.edsom.vastralok.repository.ProductRepository;
import com.edsom.vastralok.repository.UserRepository;
import com.edsom.vastralok.repository.WishlistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class WishlistService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CartService cartService;

    private WishList createNewWishlistForUser(User user) {
        WishList wishlist = new WishList();
        wishlist.setUser(user);
        return wishlistRepository.save(wishlist);
    }


    public ApiResponse<?> addToWishlist(String email, Long productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No user found"));

        WishList wishList = wishlistRepository.findByUser(user)
                .orElseGet(() -> createNewWishlistForUser(user));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("No product found with this product Id"));

        if (wishList.getProductList().contains(product)) {
            return new ApiResponse<>(false, "Already Present", null);
        }
        wishList.getProductList().add(product);
        wishlistRepository.save(wishList);
        return new ApiResponse<>(true, "Item added to wishlist", null);

    }

    public ApiResponse<?> removeFromWishlist(String email, Long productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No user found"));

        WishList wishList = wishlistRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("No wishlist found"));
//        WishList wishList = wishlistRepository.findByUser(user)
//                .orElseGet(()-> createNewWishlistForUser(user));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("No product found with this product Id"));

        wishList.getProductList().remove(product);

        wishlistRepository.save(wishList);
        return new ApiResponse<>(true, "Item removed from wishlist", null);
    }

    public ApiResponse<?> getWishlistProducts(String email, int page, int size) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No user found"));

        WishList wishList = wishlistRepository.findByUserId(user.getId())
                .orElse(null);

        if (wishList == null) {
            return new ApiResponse<>(true, "No products in wishlist", Map.of("data", Collections.emptyList(), "totalElements", 0, "hasNext", false));
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> pagedProducts = wishlistRepository.findProductsByWishListId(wishList.getId(), pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("data", pagedProducts.getContent());
        response.put("totalElements", pagedProducts.getTotalElements());
        response.put("hasNext", pagedProducts.hasNext());

        return new ApiResponse<>(true, "Wishlist products fetched", response);
    }
}
