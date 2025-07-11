package com.bookstore.controller.api;

import com.bookstore.dto.OrderDto;
import com.bookstore.dto.PageRequestDto;
import com.bookstore.dto.PageResponseDto;
import com.bookstore.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDto.Response> createOrder(
            @RequestParam Long userId,
            @Valid @RequestBody OrderDto.Request request) {
        log.info("주문 생성 요청: userId={}", userId);
        OrderDto.Response response = orderService.createOrder(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PageResponseDto<OrderDto.Response>> getMyOrders(
            @RequestParam Long userId,
            @ModelAttribute PageRequestDto pageRequest) {
        log.info("내 주문 목록 조회 요청: userId={}", userId);
        PageResponseDto<OrderDto.Response> response = orderService.getOrdersByUser(userId, pageRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto.Response> getOrder(
            @PathVariable Long id,
            @RequestParam Long userId) {
        log.info("주문 상세 조회 요청: id={}, userId={}", id, userId);
        OrderDto.Response response = orderService.getOrderById(id);
        
        // 권한 확인 (본인의 주문만 조회 가능)
        if (!response.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("주문을 조회할 권한이 없습니다.");
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable Long id,
            @RequestParam Long userId) {
        log.info("주문 취소 요청: id={}, userId={}", id, userId);
        orderService.cancelOrder(id, userId);
        return ResponseEntity.ok().build();
    }
}

