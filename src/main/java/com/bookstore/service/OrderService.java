package com.bookstore.service;

import com.bookstore.dto.OrderDto;
import com.bookstore.dto.PageRequestDto;
import com.bookstore.dto.PageResponseDto;
import com.bookstore.entity.*;
import com.bookstore.exception.EntityNotFoundException;
import com.bookstore.exception.InsufficientStockException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.OrderItemRepository;
import com.bookstore.repository.UserRepository;
import com.bookstore.util.OrderNumberGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderNumberGenerator orderNumberGenerator;
    private final BookService bookService;

    @Transactional
    public OrderDto.Response createOrder(Long userId, OrderDto.Request request) {
        log.info("주문 생성 시작: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자", userId));

        Order order = Order.builder()
                .orderNumber(orderNumberGenerator.generateOrderNumber())
                .user(user)
                .orderDate(LocalDateTime.now())
                .shippingAddress(request.getShippingAddress())
                .shippingPhone(request.getShippingPhone())
                .recipientName(request.getRecipientName())
                .paymentMethod(request.getPaymentMethod())
                .memo(request.getMemo())
                .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO)
                .build();

        // 주문 아이템 추가
        for (OrderDto.OrderItemRequest itemRequest : request.getOrderItems()) {
            Book book = bookRepository.findById(itemRequest.getBookId())
                    .orElseThrow(() -> new EntityNotFoundException("도서", itemRequest.getBookId()));

            // 재고 확인 및 감소
            bookService.decreaseStock(book.getId(), itemRequest.getQuantity());

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .book(book)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(book.getDiscountedPrice())
                    .build();
            orderItem.calculateTotalPrice();

            order.addOrderItem(orderItem);
        }

        // 총 금액 계산
        order.calculateTotalAmount();

        Order savedOrder = orderRepository.save(order);

        // 판매량 증가
        for (OrderItem item : savedOrder.getOrderItems()) {
            bookService.increaseSalesCount(item.getBook().getId(), item.getQuantity());
        }

        log.info("주문 생성 완료: orderNumber={}", savedOrder.getOrderNumber());
        return OrderDto.Response.from(savedOrder);
    }

    public OrderDto.Response getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("주문", id));
        return OrderDto.Response.from(order);
    }

    public OrderDto.Response getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new EntityNotFoundException("주문을 찾을 수 없습니다. 주문번호: " + orderNumber));
        return OrderDto.Response.from(order);
    }

    public PageResponseDto<OrderDto.Response> getOrdersByUser(Long userId, PageRequestDto pageRequest) {
        log.info("사용자 주문 목록 조회: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자", userId));

        Page<Order> orderPage = orderRepository.findByUserOrderByOrderDateDesc(user, pageRequest.getPageable());
        Page<OrderDto.Response> responsePage = orderPage.map(OrderDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    public PageResponseDto<OrderDto.Response> getOrders(PageRequestDto pageRequest, OrderDto.SearchRequest searchRequest) {
        log.info("주문 목록 조회: page={}, size={}", pageRequest.getPage(), pageRequest.getSize());

        Sort sort = Sort.by(Sort.Direction.DESC, "orderDate");
        if (pageRequest.getSortBy() != null) {
            Sort.Direction direction = "desc".equalsIgnoreCase(pageRequest.getSortDirection()) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
            sort = Sort.by(direction, pageRequest.getSortBy());
        }

        Page<Order> orderPage = orderRepository.findOrdersWithFilters(
                searchRequest != null ? searchRequest.getUserId() : null,
                searchRequest != null ? searchRequest.getUserName() : null,
                searchRequest != null ? searchRequest.getStatus() : null,
                searchRequest != null ? searchRequest.getStartDate() : null,
                searchRequest != null ? searchRequest.getEndDate() : null,
                searchRequest != null ? searchRequest.getMinAmount() : null,
                searchRequest != null ? searchRequest.getMaxAmount() : null,
                pageRequest.getPageable(sort)
        );

        Page<OrderDto.Response> responsePage = orderPage.map(OrderDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    @Transactional
    public OrderDto.Response updateOrderStatus(Long id, OrderDto.StatusUpdateRequest request) {
        log.info("주문 상태 변경: id={}, status={}", id, request.getStatus());

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("주문", id));

        order.setStatus(request.getStatus());
        if (request.getMemo() != null) {
            order.setMemo(request.getMemo());
        }

        Order updatedOrder = orderRepository.save(order);
        log.info("주문 상태 변경 완료: orderNumber={}", updatedOrder.getOrderNumber());

        return OrderDto.Response.from(updatedOrder);
    }

    @Transactional
    public void cancelOrder(Long id, Long userId) {
        log.info("주문 취소: id={}, userId={}", id, userId);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("주문", id));

        // 권한 확인
        if (!order.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("주문을 취소할 권한이 없습니다.");
        }

        // 취소 가능 상태 확인
        if (!order.isCancellable()) {
            throw new IllegalStateException("취소할 수 없는 주문 상태입니다.");
        }

        // 재고 복구
        for (OrderItem item : order.getOrderItems()) {
            bookService.increaseStock(item.getBook().getId(), item.getQuantity());
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);

        log.info("주문 취소 완료: orderNumber={}", order.getOrderNumber());
    }

    // AdminViewController에서 사용하는 메서드들
    public Long getTotalOrderCount() {
        return orderRepository.count();
    }

    public List<OrderDto.Response> getRecentOrders(int limit) {
        log.info("최근 주문 조회: limit={}", limit);
        PageRequestDto pageRequest = PageRequestDto.builder()
                .page(1)
                .size(limit)
                .sortBy("createdAt")
                .sortDirection("desc")
                .build();
        
        Page<Order> orderPage = orderRepository.findAll(pageRequest.getPageable());
        return orderPage.getContent().stream()
                .map(OrderDto.Response::from)
                .collect(Collectors.toList());
    }

    public List<OrderDto.Response> getOrdersByUserId(Long userId) {
        log.info("사용자별 주문 조회: userId={}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자", userId));
        
        List<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user);
        return orders.stream()
                .map(OrderDto.Response::from)
                .collect(Collectors.toList());
    }
}

