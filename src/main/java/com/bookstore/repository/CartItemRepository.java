package com.bookstore.repository;

import com.bookstore.entity.Book;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // 장바구니(Cart) 기준으로 아이템 목록 조회
    List<CartItem> findByCartOrderByCreatedAtDesc(Cart cart);

    // 장바구니(Cart)와 Book 기준으로 아이템 조회
    Optional<CartItem> findByCartAndBook(Cart cart, Book book);

    // 장바구니(Cart)와 Book 기준으로 아이템 삭제
    void deleteByCartAndBook(Cart cart, Book book);

    // 장바구니(Cart) 전체 아이템 삭제
    void deleteByCart(Cart cart);

    // 장바구니(Cart) 내 아이템 개수
    @Query("SELECT COUNT(ci) FROM CartItem ci WHERE ci.cart = :cart")
    Long countByCart(@Param("cart") Cart cart);

    // 장바구니(Cart) 총 금액
    @Query("SELECT SUM(ci.quantity * ci.book.price * (1 - ci.book.discountRate / 100)) FROM CartItem ci WHERE ci.cart = :cart")
    Double getTotalAmountByCart(@Param("cart") Cart cart);

    // 선택된 아이템들 삭제 (Cart 기준)
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.id IN :ids AND ci.cart = :cart")
    void deleteSelectedItems(@Param("ids") List<Long> ids, @Param("cart") Cart cart);

    // 재고 없는 상품들 조회 (Cart와 무관, 전체 조회)
    @Query("SELECT ci FROM CartItem ci WHERE ci.book.stockQuantity = 0 OR ci.book.status != 'ON_SALE'")
    List<CartItem> findUnavailableItems();
}
