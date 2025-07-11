package com.bookstore.repository;

import com.bookstore.entity.Book;
import com.bookstore.entity.Order;
import com.bookstore.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrder(Order order);

    List<OrderItem> findByBook(Book book);

    // 베스트셀러 통계 (판매량 기준)
    @Query("SELECT oi.book, SUM(oi.quantity) as totalSold FROM OrderItem oi " +
           "JOIN oi.order o WHERE o.status NOT IN ('CANCELLED', 'REFUNDED') " +
           "AND o.orderDate >= :startDate " +
           "GROUP BY oi.book ORDER BY totalSold DESC")
    List<Object[]> findBestSellingBooks(@Param("startDate") LocalDateTime startDate);

    // 특정 도서의 판매 통계
    @Query("SELECT SUM(oi.quantity), SUM(oi.totalPrice) FROM OrderItem oi " +
           "JOIN oi.order o WHERE oi.book = :book AND o.status NOT IN ('CANCELLED', 'REFUNDED')")
    Object[] getBookSalesStatistics(@Param("book") Book book);

    // 월별 도서 판매 통계
    @Query("SELECT YEAR(o.orderDate), MONTH(o.orderDate), oi.book, SUM(oi.quantity) FROM OrderItem oi " +
           "JOIN oi.order o WHERE o.status NOT IN ('CANCELLED', 'REFUNDED') " +
           "GROUP BY YEAR(o.orderDate), MONTH(o.orderDate), oi.book " +
           "ORDER BY YEAR(o.orderDate) DESC, MONTH(o.orderDate) DESC, SUM(oi.quantity) DESC")
    List<Object[]> getMonthlyBookSalesStatistics();
}

