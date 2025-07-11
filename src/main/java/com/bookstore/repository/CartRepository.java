package com.bookstore.repository;

import com.bookstore.entity.Cart;
import com.bookstore.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // 사용자별 장바구니 조회
    Optional<Cart> findByUser(User user);

    // userId로 바로 조회
    Optional<Cart> findByUserId(Long userId);
}
