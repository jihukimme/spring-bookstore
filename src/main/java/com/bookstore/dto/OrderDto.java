package com.bookstore.dto;

import com.bookstore.entity.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotEmpty(message = "주문 상품은 필수입니다.")
        private List<OrderItemRequest> orderItems;

        @NotBlank(message = "배송 주소는 필수입니다.")
        @Size(max = 500, message = "배송 주소는 500자 이하여야 합니다.")
        private String shippingAddress;

        @Size(max = 20, message = "배송 연락처는 20자 이하여야 합니다.")
        private String shippingPhone;

        @NotBlank(message = "수령인 이름은 필수입니다.")
        @Size(max = 100, message = "수령인 이름은 100자 이하여야 합니다.")
        private String recipientName;

        private String paymentMethod;

        @Size(max = 500, message = "메모는 500자 이하여야 합니다.")
        private String memo;

        private BigDecimal discountAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemRequest {
        private Long bookId;
        private Integer quantity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String orderNumber;
        private UserDto.Response user;
        private LocalDateTime orderDate;
        private Order.OrderStatus status;
        private BigDecimal totalAmount;
        private BigDecimal discountAmount;
        private BigDecimal finalAmount;
        private String shippingAddress;
        private String shippingPhone;
        private String recipientName;
        private String paymentMethod;
        private String paymentStatus;
        private String memo;
        private List<OrderItemDto.Response> orderItems;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response from(Order order) {
            return Response.builder()
                    .id(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .user(order.getUser() != null ? UserDto.Response.from(order.getUser()) : null)
                    .orderDate(order.getOrderDate())
                    .status(order.getStatus())
                    .totalAmount(order.getTotalAmount())
                    .discountAmount(order.getDiscountAmount())
                    .finalAmount(order.getFinalAmount())
                    .shippingAddress(order.getShippingAddress())
                    .shippingPhone(order.getShippingPhone())
                    .recipientName(order.getRecipientName())
                    .paymentMethod(order.getPaymentMethod())
                    .paymentStatus(order.getPaymentStatus())
                    .memo(order.getMemo())
                    .orderItems(order.getOrderItems() != null ?
                            order.getOrderItems().stream()
                                    .map(OrderItemDto.Response::from)
                                    .collect(Collectors.toList()) : null)
                    .createdAt(order.getCreatedAt())
                    .updatedAt(order.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchRequest {
        private String userId;
        private String userName;
        private String customerName; // OrderDao에서 사용
        private Order.OrderStatus status;
        private String paymentStatus;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private BigDecimal minAmount;
        private BigDecimal maxAmount;
        private String orderNumber;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusUpdateRequest {
        private Order.OrderStatus status;
        private String memo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private Long totalOrders;
        private BigDecimal totalAmount;
        private Long pendingOrders;
        private Long shippedOrders;
        private Long deliveredOrders;
        private Long cancelledOrders;
    }
}

