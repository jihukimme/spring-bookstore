package com.bookstore.repository;

import com.bookstore.entity.Order;
import com.bookstore.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    // 사용자별 주문 조회
    Page<Order> findByUserOrderByOrderDateDesc(User user, Pageable pageable);
    
    // 사용자별 주문 조회 (생성일 기준)
    List<Order> findByUserOrderByCreatedAtDesc(User user);

    // 상태별 주문 조회
    Page<Order> findByStatus(Order.OrderStatus status, Pageable pageable);

    // 관리자용 주문 검색
    @Query("SELECT o FROM Order o JOIN o.user u WHERE " +
           "(:userId IS NULL OR u.userId LIKE %:userId%) AND " +
           "(:userName IS NULL OR u.name LIKE %:userName%) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:startDate IS NULL OR o.orderDate >= :startDate) AND " +
           "(:endDate IS NULL OR o.orderDate <= :endDate) AND " +
           "(:minAmount IS NULL OR o.finalAmount >= :minAmount) AND " +
           "(:maxAmount IS NULL OR o.finalAmount <= :maxAmount)")
    Page<Order> findOrdersWithFilters(
            @Param("userId") String userId,
            @Param("userName") String userName,
            @Param("status") Order.OrderStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            Pageable pageable
    );

    // 특정 기간 주문 통계
    @Query("SELECT COUNT(o), SUM(o.finalAmount) FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    Object[] getOrderStatistics(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // 월별 매출 통계
    @Query("SELECT YEAR(o.orderDate), MONTH(o.orderDate), SUM(o.finalAmount) FROM Order o " +
           "WHERE o.status NOT IN ('CANCELLED', 'REFUNDED') " +
           "GROUP BY YEAR(o.orderDate), MONTH(o.orderDate) " +
           "ORDER BY YEAR(o.orderDate) DESC, MONTH(o.orderDate) DESC")
    List<Object[]> getMonthlySalesStatistics();

    // 사용자별 주문 통계
    @Query("SELECT COUNT(o), SUM(o.finalAmount) FROM Order o WHERE o.user = :user AND o.status NOT IN ('CANCELLED', 'REFUNDED')")
    Object[] getUserOrderStatistics(@Param("user") User user);

    // 최근 주문 조회
    @Query("SELECT o FROM Order o WHERE o.orderDate >= :date ORDER BY o.orderDate DESC")
    Page<Order> findRecentOrders(@Param("date") LocalDateTime date, Pageable pageable);
}

