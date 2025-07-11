package com.bookstore.dto;

import com.bookstore.entity.CartItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CartItemDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotNull(message = "도서 ID는 필수입니다.")
        private Long bookId;

        @NotNull(message = "수량은 필수입니다.")
        @Min(value = 1, message = "수량은 1개 이상이어야 합니다.")
        private Integer quantity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private BookDto.Response book;
        private Integer quantity;
        private BigDecimal totalPrice;
        private boolean available; // 재고 및 판매 상태 확인
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response from(CartItem cartItem) {
            boolean available = cartItem.getBook().isInStock();
            
            return Response.builder()
                    .id(cartItem.getId())
                    .book(cartItem.getBook() != null ? BookDto.Response.from(cartItem.getBook()) : null)
                    .quantity(cartItem.getQuantity())
                    .totalPrice(cartItem.getPrice())
                    .available(available)
                    .createdAt(cartItem.getCreatedAt())
                    .updatedAt(cartItem.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @NotNull(message = "수량은 필수입니다.")
        @Min(value = 1, message = "수량은 1개 이상이어야 합니다.")
        private Integer quantity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private List<Response> items;
        private Integer totalItems;
        private BigDecimal totalAmount;
        private Integer availableItems;
        private Integer unavailableItems;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeleteRequest {
        private List<Long> cartItemIds;
    }
}

