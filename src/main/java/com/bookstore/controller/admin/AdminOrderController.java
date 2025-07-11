package com.bookstore.controller.admin;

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
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<PageResponseDto<OrderDto.Response>> getOrders(
            @ModelAttribute PageRequestDto pageRequest,
            @ModelAttribute OrderDto.SearchRequest searchRequest) {
        log.info("주문 목록 조회 요청: page={}, size={}", pageRequest.getPage(), pageRequest.getSize());
        PageResponseDto<OrderDto.Response> response = orderService.getOrders(pageRequest, searchRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto.Response> getOrder(@PathVariable Long id) {
        log.info("주문 상세 조회 요청: id={}", id);
        OrderDto.Response response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/order-number/{orderNumber}")
    public ResponseEntity<OrderDto.Response> getOrderByOrderNumber(@PathVariable String orderNumber) {
        log.info("주문번호로 주문 조회 요청: orderNumber={}", orderNumber);
        OrderDto.Response response = orderService.getOrderByOrderNumber(orderNumber);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDto.Response> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderDto.StatusUpdateRequest request) {
        log.info("주문 상태 변경 요청: id={}, status={}", id, request.getStatus());
        OrderDto.Response response = orderService.updateOrderStatus(id, request);
        return ResponseEntity.ok(response);
    }
}

