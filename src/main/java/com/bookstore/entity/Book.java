package com.bookstore.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "isbn", unique = true, nullable = false, length = 20)
    private String isbn;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "author", nullable = false, length = 100)
    private String author;

    @Column(name = "publisher", nullable = false, length = 100)
    private String publisher;

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "discount_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountRate = BigDecimal.ZERO;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "preview_url", length = 500)
    private String previewUrl; // PDF 미리보기 URL

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(name = "book_size", length = 50)
    private String bookSize; // 책 크기 (예: 152*225mm)

    @Column(name = "weight")
    private Integer weight; // 무게(g)

    @Column(name = "stock_quantity", nullable = false)
    @Builder.Default
    private Integer stockQuantity = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private BookStatus status = BookStatus.ON_SALE;

    @Column(name = "rating", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(name = "review_count")
    @Builder.Default
    private Integer reviewCount = 0;

    @Column(name = "sales_count")
    @Builder.Default
    private Integer salesCount = 0;

    @Column(name = "sales_index", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal salesIndex = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CartItem> cartItems = new ArrayList<>();

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Review> reviews = new ArrayList<>();

    public enum BookStatus {
        ON_SALE("판매중"),
        OUT_OF_PRINT("절판"),
        TEMPORARILY_OUT_OF_STOCK("일시품절"),
        EXPECTED_ARRIVAL("입고예정");

        private final String description;

        BookStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 할인된 가격 계산
    public BigDecimal getDiscountedPrice() {
        if (discountRate == null || discountRate.compareTo(BigDecimal.ZERO) == 0) {
            return price;
        }
        BigDecimal discountAmount = price.multiply(discountRate).divide(BigDecimal.valueOf(100));
        return price.subtract(discountAmount);
    }

    // 재고 확인
    public boolean isInStock() {
        return stockQuantity > 0 && status == BookStatus.ON_SALE;
    }

    // 재고 감소
    public void decreaseStock(int quantity) {
        if (stockQuantity < quantity) {
            throw new IllegalArgumentException("재고가 부족합니다.");
        }
        this.stockQuantity -= quantity;
        if (this.stockQuantity == 0) {
            this.status = BookStatus.TEMPORARILY_OUT_OF_STOCK;
        }
    }

    // 재고 증가
    public void increaseStock(int quantity) {
        this.stockQuantity += quantity;
        if (this.status == BookStatus.TEMPORARILY_OUT_OF_STOCK && this.stockQuantity > 0) {
            this.status = BookStatus.ON_SALE;
        }
    }
}

