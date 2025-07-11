package com.bookstore.dto;

import com.bookstore.entity.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderItemDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private BookDto.Response book;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response from(OrderItem orderItem) {
            return Response.builder()
                    .id(orderItem.getId())
                    .book(orderItem.getBook() != null ? BookDto.Response.from(orderItem.getBook()) : null)
                    .quantity(orderItem.getQuantity())
                    .unitPrice(orderItem.getUnitPrice())
                    .totalPrice(orderItem.getTotalPrice())
                    .createdAt(orderItem.getCreatedAt())
                    .updatedAt(orderItem.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalesStatistics {
        private BookDto.Response book;
        private Long totalQuantity;
        private BigDecimal totalAmount;
        private LocalDateTime lastOrderDate;
    }
}

