package com.edsom.vastralok.controller;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.CheckoutDTO;
import com.edsom.vastralok.dto.ReturnItemsListDTO;
import com.edsom.vastralok.dto.ReviewDTO;
import com.edsom.vastralok.entity.Review;
import com.edsom.vastralok.enums.Size;
import com.edsom.vastralok.jwt.JwtUtils;
import com.edsom.vastralok.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserCO {

    @Autowired
    CartService cartService;
    @Autowired
    ReviewService reviewService;
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private OrderService orderService;
    @Autowired
    private WishlistService wishlistService;
    @Autowired
    ReturnService returnService;
    @Autowired
    ProductService productService;

    @GetMapping("/userDetails")
    public ApiResponse<?> getUserByName(@RequestHeader("Authorization") String token) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return userService.getUserByUserName(username);
    }

    //Order
    @PostMapping("/order/checkout")
    public ApiResponse<?> createCheckoutDraft(@RequestHeader("Authorization") String token, @RequestBody @Valid CheckoutDTO checkoutDTO) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return orderService.createCheckoutDraft(username, checkoutDTO);
    }

//    @PostMapping("/order/finalize")
//    public ApiResponse<?> finalizeOrder(@RequestHeader("Authorization") String token, @RequestParam Long orderDraftId) {
//        token = token.substring(7);
//        String email = jwtUtils.extractUsername(token);
//        return orderService.finalizeOrder(email, orderDraftId);
//    }

    @GetMapping("/orders/orderHistory")
    public ApiResponse<?> getMyOrders(@RequestHeader("Authorization") String token, @RequestParam int page, @RequestParam int pageSize) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return orderService.myOrders(username, page, pageSize);
    }

    //Cart
    @PostMapping("/cart/add")
    public ApiResponse<?> addToCart(@RequestHeader("Authorization") String token, @RequestParam Long productId, @RequestParam int quantity, @RequestParam Size size) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return cartService.addToCart(username, productId, quantity, size);
    }

    @DeleteMapping("/cart/remove")
    public ApiResponse<?> removeFromCart(@RequestHeader("Authorization") String token, @RequestParam Long cartId) {
        return cartService.removeFromCart(cartId);
    }

    @PutMapping("/cart/update")
    public ApiResponse<?> updateCartItemSize(@RequestHeader("Authorization") String token, @RequestParam Long cartId, @RequestParam Size newSize, @RequestParam int quantity) {
        return cartService.updateCartItemSize(cartId, quantity, newSize);
    }

    @GetMapping("/getCart")
    public ApiResponse<?> getCartItems(@RequestHeader("Authorization") String token) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return cartService.getCartItems(username);
    }


// Wishlist

    @PostMapping("/wishlist/add")
    public ApiResponse<?> addToWishlist(@RequestHeader("Authorization") String token, @RequestParam Long productId) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return wishlistService.addToWishlist(username, productId);
    }

    @DeleteMapping("/wishlist/remove")
    public ApiResponse<?> removeFromWishlist(@RequestHeader("Authorization") String token, @RequestParam Long productId) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return wishlistService.removeFromWishlist(username, productId);
    }

    @GetMapping("/wishlist/get")
    public ApiResponse<?> getWishlist(@RequestHeader("Authorization") String token,
                                      @RequestParam(defaultValue = "0") Integer pageno,
                                      @RequestParam(defaultValue = "10") Integer pagesize) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return wishlistService.getWishlistProducts(username, pageno, pagesize);
    }

    //Review
    @PostMapping("/review/add")
    public ApiResponse<?> addReview(@RequestHeader("Authorization") String token,  @Valid @RequestBody ReviewDTO reviewData) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return reviewService.addReview(username, reviewData);
    }

    //ReturnRequest

    @PostMapping("/return/request")
    public ApiResponse<?> returnRequest(@RequestHeader("Authorization") String token,
                                        @RequestBody @Valid List<ReturnItemsListDTO> orderItems,
                                        @RequestParam Long orderId) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return returnService.initiateReturn(orderItems,orderId, username);
    }

    @PutMapping("/review/edit")
    public ApiResponse<?> updateReview(@RequestHeader("Authorization") String token, @RequestParam Long id,  @Valid @RequestBody ReviewDTO reviewData){
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return reviewService.updateReview(username, id, reviewData);
    }

    @GetMapping("/order/byId")
    public ApiResponse<?> getOrderByID(@RequestHeader("Authorization") String token,
                                       @RequestParam Long orderId){
        return orderService.getOrderByID(orderId);
    }

    @DeleteMapping("/review/delete")
    public ApiResponse<?> deleteReview(@RequestHeader("Authorization") String token,
                                       @RequestParam Long reviewId) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return reviewService.deleteReview(username, reviewId);
    }




}
