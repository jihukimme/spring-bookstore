package com.bookstore.controller.admin;

import com.bookstore.dto.OrderDto;
import com.bookstore.dto.PageRequestDto;
import com.bookstore.dto.PageResponseDto;
import com.bookstore.dto.UserDto;
import com.bookstore.entity.User;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;
    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<PageResponseDto<UserDto.Response>> getUsers(
            @ModelAttribute PageRequestDto pageRequest,
            @ModelAttribute UserDto.SearchRequest searchRequest) {
        log.info("회원 목록 조회 요청: page={}, size={}", pageRequest.getPage(), pageRequest.getSize());
        PageResponseDto<UserDto.Response> response = userService.getUsers(pageRequest, searchRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto.Response> getUser(@PathVariable Long id) {
        log.info("회원 상세 조회 요청: id={}", id);
        UserDto.Response response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user-id/{userId}")
    public ResponseEntity<UserDto.Response> getUserByUserId(@PathVariable String userId) {
        log.info("사용자 ID로 회원 조회 요청: userId={}", userId);
        UserDto.Response response = userService.getUserByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/orders")
    public ResponseEntity<PageResponseDto<OrderDto.Response>> getUserOrders(
            @PathVariable Long id,
            @ModelAttribute PageRequestDto pageRequest) {
        log.info("회원 주문 내역 조회 요청: userId={}", id);
        PageResponseDto<OrderDto.Response> response = orderService.getOrdersByUser(id, pageRequest);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateUserStatus(
            @PathVariable Long id,
            @RequestParam User.UserStatus status) {
        log.info("회원 상태 변경 요청: id={}, status={}", id, status);
        userService.updateUserStatus(id, status);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/grade")
    public ResponseEntity<Void> updateUserGrade(
            @PathVariable Long id,
            @RequestParam User.UserGrade grade) {
        log.info("회원 등급 변경 요청: id={}, grade={}", id, grade);
        userService.updateUserGrade(id, grade);
        return ResponseEntity.ok().build();
    }
}

