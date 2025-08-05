package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.entity.CartItem;
import com.edsom.vastralok.entity.Product;
import com.edsom.vastralok.entity.ProductVariant;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.enums.Size;
import com.edsom.vastralok.repository.CartItemRepository;
import com.edsom.vastralok.repository.ProductRepository;
import com.edsom.vastralok.repository.ProductVariantRepository;
import com.edsom.vastralok.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private SendEmailService emailService;

    @Autowired
    private ProductVariantRepository productVariantRepository;

//    public ApiResponse<?> addToCart(String email, Long productId, int quantity, Size size) {
//        Product product = productRepository.findById(productId)
//                .orElseThrow(() -> new RuntimeException("Product not found"));
//
//        CartItem finalItem = null;
//
//        User user = userRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("Wrong user"));
//        CartItem existingCartItem = cartRepository.findByUserAndProductAndSize(user, product,size);
//
//        List<ProductVariant> productVariants = product.getVariants();
//        for (ProductVariant variant :productVariants) {
//            if(variant.getSize() == size && variant.getStock()> quantity){
//                if (existingCartItem != null) {
//                    existingCartItem.setQuantity(existingCartItem.getQuantity() + quantity);
//                    existingCartItem.setSize(size);
//                    cartRepository.save(existingCartItem);
//                } else {
//                    CartItem newCartItem = new CartItem();
//                    newCartItem.setUser(user);
//                    newCartItem.setProduct(product);
//                    newCartItem.setQuantity(quantity);
//                    newCartItem.setSize(size);
//                    finalItem = cartRepository.save(newCartItem);
//                }
//            }
//
//        }
//        return new ApiResponse<>(true, "Added to cart",finalItem);
//
//    }
    @Transactional
    public ApiResponse<?> addToCart(String email, Long productId, int quantity, Size size) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Wrong user"));

        CartItem finalItem = null;
        CartItem existingCartItem = cartRepository.findByUserAndProductAndSize(user, product, size);

        ProductVariant matchedVariant = null;
        for (ProductVariant variant : product.getVariants()) {
            if (variant.getSize() == size) {
                matchedVariant = variant;
                break;
            }
        }

        if (matchedVariant == null) {
            throw new RuntimeException("Selected size not available for this product");
        }

        if (matchedVariant.getStock() < quantity) {
            throw new RuntimeException("Not enough stock available for selected size");
        }

        if (existingCartItem != null) {
            existingCartItem.setQuantity(existingCartItem.getQuantity() + quantity);
            finalItem = cartRepository.save(existingCartItem);
        } else {
            CartItem newCartItem = new CartItem();
            newCartItem.setUser(user);
            newCartItem.setProduct(product);
            newCartItem.setQuantity(quantity);
            newCartItem.setSize(size);
            finalItem = cartRepository.save(newCartItem);
        }

        // Decrease stock
//        matchedVariant.setStock(matchedVariant.getStock() - quantity);
//        productVariantRepository.save(matchedVariant);

        return new ApiResponse<>(true, "Added to cart", finalItem);
    }


    @Transactional
    public ApiResponse<Void> removeFromCart(Long cartId) {
        CartItem cartItem = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        cartRepository.delete(cartItem);
        return new ApiResponse<>(true, "Item removed from cart successfully", null);
    }


    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
    }

    @Transactional
    public ApiResponse<?> updateCartItemSize(Long cartId,int newQuantity, Size newSize){
    CartItem oldCartItem = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        Product product = oldCartItem.getProduct();
        User user = oldCartItem.getUser();
        Size oldSize = oldCartItem.getSize();

        int oldCartItemQuantity = oldCartItem.getQuantity();

        CartItem existingNewSizeCartItem = cartRepository.findByUserAndProductAndSize(user, product, newSize);

        if (existingNewSizeCartItem != null) {
            if (existingNewSizeCartItem.getProduct().getVariants().stream().anyMatch(productVariant -> productVariant.getSize()==newSize && productVariant.getStock()>=oldCartItemQuantity)){
                existingNewSizeCartItem.setQuantity(newQuantity);
                cartRepository.save(existingNewSizeCartItem);
                if (!Objects.equals(oldCartItem.getId(), existingNewSizeCartItem.getId())){
                    cartRepository.delete(oldCartItem);
                }
            }else {
                return new ApiResponse<>(false,"Unable to change Size", Map.of("error", "Stock not available for given Size "+newSize));
            }
        } else {
            oldCartItem.setSize(newSize);
            oldCartItem.setQuantity(newQuantity);
            cartRepository.save(oldCartItem);
        }

        // Update stock
//        oldVariant.setStock(oldVariant.getStock() + quantity); // Returning old size stock
//        newVariant.setStock(newVariant.getStock() - quantity); // Reducing new size stock

//        productVariantRepository.save(oldVariant);
//        productVariantRepository.save(newVariant);

        return new ApiResponse<>(true, "Cart item size updated successfully", null);
    }

    public ApiResponse<?> getCartItems(String email){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new RuntimeException("No user found"));
        List<CartItem> cartItems = cartRepository.findByUserAndIsOrderedOrderByIdDesc(user, false);
        return new ApiResponse<>(true,"Cart:", cartItems);
    }
}

