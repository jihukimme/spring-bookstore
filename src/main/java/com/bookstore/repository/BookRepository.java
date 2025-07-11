package com.bookstore.repository;

import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    // 카테고리별 도서 조회
    Page<Book> findByCategory(Category category, Pageable pageable);

    // 상태별 도서 조회
    Page<Book> findByStatus(Book.BookStatus status, Pageable pageable);

    // 관리자용 도서 검색
    @Query("SELECT b FROM Book b WHERE " +
           "(:title IS NULL OR b.title LIKE %:title%) AND " +
           "(:publisher IS NULL OR b.publisher LIKE %:publisher%) AND " +
           "(:author IS NULL OR b.author LIKE %:author%) AND " +
           "(:status IS NULL OR b.status = :status) AND " +
           "(:stockQuantity IS NULL OR b.stockQuantity >= :stockQuantity) AND " +
           "(:startDate IS NULL OR b.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR b.createdAt <= :endDate)")
    Page<Book> findBooksWithFilters(
            @Param("title") String title,
            @Param("publisher") String publisher,
            @Param("author") String author,
            @Param("status") Book.BookStatus status,
            @Param("stockQuantity") Integer stockQuantity,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    // 사용자용 도서 검색
    @Query("SELECT b FROM Book b WHERE " +
           "b.status = 'ON_SALE' AND " +
           "(b.title LIKE %:keyword% OR b.author LIKE %:keyword% OR b.publisher LIKE %:keyword%)")
    Page<Book> searchBooks(@Param("keyword") String keyword, Pageable pageable);

    // 베스트셀러 조회
    @Query("SELECT b FROM Book b WHERE b.status = 'ON_SALE' ORDER BY b.salesCount DESC")
    Page<Book> findBestSellers(Pageable pageable);

    // 신간 도서 조회
    @Query("SELECT b FROM Book b WHERE b.status = 'ON_SALE' ORDER BY b.createdAt DESC")
    Page<Book> findNewBooks(Pageable pageable);

    // 추천 도서 조회 (평점 높은 순)
    @Query("SELECT b FROM Book b WHERE b.status = 'ON_SALE' AND b.reviewCount >= 10 ORDER BY b.rating DESC")
    Page<Book> findRecommendedBooks(Pageable pageable);

    // 재고 부족 도서 조회
    @Query("SELECT b FROM Book b WHERE b.stockQuantity <= :threshold")
    List<Book> findLowStockBooks(@Param("threshold") Integer threshold);

    // 카테고리별 인기 도서
    @Query("SELECT b FROM Book b WHERE b.category = :category AND b.status = 'ON_SALE' ORDER BY b.salesCount DESC")
    Page<Book> findPopularBooksByCategory(@Param("category") Category category, Pageable pageable);
}

