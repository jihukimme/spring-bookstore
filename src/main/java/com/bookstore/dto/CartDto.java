package com.bookstore.dto;

import com.bookstore.entity.Cart;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CartDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long userId;
        private List<CartItemDto.Response> items;
        private Integer totalItems;           // 전체 아이템 개수
        private BigDecimal totalPrice;        // 전체 금액
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        // Cart 엔티티로부터 DTO 변환
        public static Response from(Cart cart) {
            List<CartItemDto.Response> itemDtos = cart.getItems().stream()
                    .map(CartItemDto.Response::from)
                    .toList();

            int totalItems = itemDtos.stream().mapToInt(CartItemDto.Response::getQuantity).sum();
            BigDecimal totalPrice = itemDtos.stream()
                    .map(CartItemDto.Response::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            return Response.builder()
                    .id(cart.getId())
                    .userId(cart.getUser().getId())
                    .items(itemDtos)
                    .totalItems(totalItems)
                    .totalPrice(totalPrice)
                    .createdAt(cart.getCreatedAt())
                    .updatedAt(cart.getUpdatedAt())
                    .build();
        }
    }
}
