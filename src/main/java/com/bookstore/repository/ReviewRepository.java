package com.bookstore.repository;

import com.bookstore.entity.Book;
import com.bookstore.entity.Review;
import com.bookstore.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByBookOrderByCreatedAtDesc(Book book, Pageable pageable);

    Page<Review> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    Optional<Review> findByUserAndBook(User user, Book book);

    boolean existsByUserAndBook(User user, Book book);

    // 도서별 평점 통계
    @Query("SELECT AVG(r.rating), COUNT(r) FROM Review r WHERE r.book = :book")
    Object[] getBookRatingStatistics(@Param("book") Book book);

    // 평점별 리뷰 조회
    Page<Review> findByBookAndRatingOrderByCreatedAtDesc(Book book, Integer rating, Pageable pageable);

    // 추천 리뷰 조회
    Page<Review> findByBookAndIsRecommendedTrueOrderByHelpfulCountDescCreatedAtDesc(Book book, Pageable pageable);

    // 최근 리뷰 조회
    @Query("SELECT r FROM Review r ORDER BY r.createdAt DESC")
    Page<Review> findRecentReviews(Pageable pageable);

    // 사용자가 작성 가능한 리뷰 확인 (구매한 상품 중 리뷰 미작성)
    @Query("SELECT DISTINCT oi.book FROM OrderItem oi " +
           "JOIN oi.order o WHERE o.user = :user AND o.status = 'DELIVERED' " +
           "AND NOT EXISTS (SELECT r FROM Review r WHERE r.user = :user AND r.book = oi.book)")
    List<Book> findReviewableBooks(@Param("user") User user);
}

