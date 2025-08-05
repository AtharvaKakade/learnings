package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.CartItem;
import com.edsom.vastralok.entity.Product;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.enums.Size;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository  extends JpaRepository<CartItem, Long> {

    Optional<User> findByUserId(Long userId);
    CartItem findByUserAndProductAndSize(User email, Product product, Size size);
    CartItem deleteByUserAndProductAndSize(User email, Product product, Size size);
    void deleteByUserId(Long userId);
    List<CartItem> findByUserAndIsOrderedOrderByIdDesc(User user, boolean ordered);

    void deleteByIsOrderedTrue(); // deletes all cart items where isOrdered = true
}
