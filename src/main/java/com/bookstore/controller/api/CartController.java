package com.bookstore.controller.api;

import com.bookstore.dto.CartDto;
import com.bookstore.dto.CartItemDto;
import com.bookstore.entity.Cart;
import com.bookstore.entity.User;
import com.bookstore.service.CartService;
import com.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<CartItemDto.Response> addToCart(
            @RequestParam Long userId,
            @Valid @RequestBody CartItemDto.Request request) {
        CartItemDto.Response response = cartService.addToCart(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<CartDto.Response> getCart(@RequestParam Long userId) {
        CartDto.Response response = cartService.getCart(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{cartItemId}")
    public ResponseEntity<CartItemDto.Response> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestParam Long userId,
            @Valid @RequestBody CartItemDto.UpdateRequest request) {
        CartItemDto.Response response = cartService.updateCartItem(userId, cartItemId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Void> removeFromCart(
            @PathVariable Long cartItemId,
            @RequestParam Long userId) {
        cartService.removeFromCart(userId, cartItemId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/selected")
    public ResponseEntity<Void> removeSelectedItems(
            @RequestParam Long userId,
            @Valid @RequestBody CartItemDto.DeleteRequest request) {
        cartService.removeSelectedItems(userId, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(@RequestParam Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getCartItemCount(@RequestParam Long userId) {
        Long count = cartService.getCartItemCount(userId);
        return ResponseEntity.ok(Map.of("count", count));
    }
}

