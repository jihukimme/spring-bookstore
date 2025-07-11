package com.bookstore.service;

import com.bookstore.dto.CartDto;
import com.bookstore.dto.CartItemDto;
import com.bookstore.entity.Book;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.User;
import com.bookstore.exception.EntityNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자", userId));
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user)
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
    }

    @Transactional
    public CartItemDto.Response addToCart(Long userId, CartItemDto.Request request) {
        User user = getUser(userId);
        Cart cart = getOrCreateCart(user);

        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new EntityNotFoundException("도서", request.getBookId()));

        if (!book.isInStock()) {
            throw new IllegalStateException("재고가 없는 상품입니다.");
        }

        Optional<CartItem> existingItem = cartItemRepository.findByCartAndBook(cart, book);

        CartItem cartItem;
        if (existingItem.isPresent()) {
            cartItem = existingItem.get();
            cartItem.increaseQuantity(request.getQuantity());
        } else {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .book(book)
                    .quantity(request.getQuantity())
                    .build();
        }

        CartItem savedItem = cartItemRepository.save(cartItem);
        return CartItemDto.Response.from(savedItem);
    }

    public CartDto.Response getCart(Long userId) {
        User user = getUser(userId);
        Cart cart = getOrCreateCart(user);
        return CartDto.Response.from(cart);
    }

    @Transactional
    public CartItemDto.Response updateCartItem(Long userId, Long cartItemId, CartItemDto.UpdateRequest request) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("장바구니 아이템", cartItemId));

        if (!cartItem.getCart().getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("장바구니 아이템을 수정할 권한이 없습니다.");
        }

        cartItem.updateQuantity(request.getQuantity());
        CartItem updatedItem = cartItemRepository.save(cartItem);
        return CartItemDto.Response.from(updatedItem);
    }

    @Transactional
    public void removeFromCart(Long userId, Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("장바구니 아이템", cartItemId));

        if (!cartItem.getCart().getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("장바구니 아이템을 삭제할 권한이 없습니다.");
        }

        cartItemRepository.delete(cartItem);
    }

    @Transactional
    public void removeSelectedItems(Long userId, CartItemDto.DeleteRequest request) {
        User user = getUser(userId);
        Cart cart = getOrCreateCart(user);
        cartItemRepository.deleteSelectedItems(request.getCartItemIds(), cart);
    }

    @Transactional
    public void clearCart(Long userId) {
        User user = getUser(userId);
        Cart cart = getOrCreateCart(user);
        cartItemRepository.deleteByCart(cart);
    }

    public Long getCartItemCount(Long userId) {
        User user = getUser(userId);
        Cart cart = getOrCreateCart(user);
        return cartItemRepository.countByCart(cart);
    }
}
