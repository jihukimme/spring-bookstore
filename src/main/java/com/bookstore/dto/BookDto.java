package com.bookstore.dto;

import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "ISBN은 필수입니다.")
        @Size(max = 20, message = "ISBN은 20자 이하여야 합니다.")
        private String isbn;

        @NotBlank(message = "도서 제목은 필수입니다.")
        @Size(max = 200, message = "도서 제목은 200자 이하여야 합니다.")
        private String title;

        @NotBlank(message = "저자는 필수입니다.")
        @Size(max = 100, message = "저자는 100자 이하여야 합니다.")
        private String author;

        @NotBlank(message = "출판사는 필수입니다.")
        @Size(max = 100, message = "출판사는 100자 이하여야 합니다.")
        private String publisher;

        @NotNull(message = "출간일은 필수입니다.")
        private LocalDate publicationDate;

        @NotNull(message = "가격은 필수입니다.")
        @DecimalMin(value = "0.0", inclusive = false, message = "가격은 0보다 커야 합니다.")
        private BigDecimal price;

        @DecimalMin(value = "0.0", message = "할인율은 0 이상이어야 합니다.")
        @DecimalMax(value = "100.0", message = "할인율은 100 이하여야 합니다.")
        private BigDecimal discountRate;

        @Size(max = 2000, message = "도서 설명은 2000자 이하여야 합니다.")
        private String description;

        @Size(max = 500, message = "이미지 URL은 500자 이하여야 합니다.")
        private String imageUrl;

        @Size(max = 500, message = "미리보기 URL은 500자 이하여야 합니다.")
        private String previewUrl;

        @Min(value = 1, message = "페이지 수는 1 이상이어야 합니다.")
        private Integer pageCount;

        @Size(max = 50, message = "도서 크기는 50자 이하여야 합니다.")
        private String bookSize;

        @Min(value = 1, message = "무게는 1 이상이어야 합니다.")
        private Integer weight;

        @Min(value = 0, message = "재고 수량은 0 이상이어야 합니다.")
        private Integer stockQuantity;

        @NotNull(message = "카테고리는 필수입니다.")
        private Long categoryId;

        public Book toEntity(Category category) {
            return Book.builder()
                    .isbn(isbn)
                    .title(title)
                    .author(author)
                    .publisher(publisher)
                    .publicationDate(publicationDate)
                    .price(price)
                    .discountRate(discountRate != null ? discountRate : BigDecimal.ZERO)
                    .description(description)
                    .imageUrl(imageUrl)
                    .previewUrl(previewUrl)
                    .pageCount(pageCount)
                    .bookSize(bookSize)
                    .weight(weight)
                    .stockQuantity(stockQuantity != null ? stockQuantity : 0)
                    .status(Book.BookStatus.ON_SALE)
                    .rating(BigDecimal.ZERO)
                    .reviewCount(0)
                    .salesCount(0)
                    .salesIndex(BigDecimal.ZERO)
                    .category(category)
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String isbn;
        private String title;
        private String author;
        private String publisher;
        private LocalDate publicationDate;
        private BigDecimal price;
        private BigDecimal discountRate;
        private BigDecimal discountedPrice;
        private String description;
        private String imageUrl;
        private String previewUrl;
        private Integer pageCount;
        private String bookSize;
        private Integer weight;
        private Integer stockQuantity;
        private Book.BookStatus status;
        private BigDecimal rating;
        private Integer reviewCount;
        private Integer salesCount;
        private BigDecimal salesIndex;
        private String categoryName;
        private Long categoryId;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response from(Book book) {
            return Response.builder()
                    .id(book.getId())
                    .isbn(book.getIsbn())
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .publisher(book.getPublisher())
                    .publicationDate(book.getPublicationDate())
                    .price(book.getPrice())
                    .discountRate(book.getDiscountRate())
                    .discountedPrice(book.getDiscountedPrice())
                    .description(book.getDescription())
                    .imageUrl(book.getImageUrl())
                    .previewUrl(book.getPreviewUrl())
                    .pageCount(book.getPageCount())
                    .bookSize(book.getBookSize())
                    .weight(book.getWeight())
                    .stockQuantity(book.getStockQuantity())
                    .status(book.getStatus())
                    .rating(book.getRating())
                    .reviewCount(book.getReviewCount())
                    .salesCount(book.getSalesCount())
                    .salesIndex(book.getSalesIndex())
                    .categoryName(book.getCategory() != null ? book.getCategory().getName() : null)
                    .categoryId(book.getCategory() != null ? book.getCategory().getId() : null)
                    .createdAt(book.getCreatedAt())
                    .updatedAt(book.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchRequest {
        private String title;
        private String publisher;
        private String author;
        private Book.BookStatus status;
        private Integer minStock;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @NotBlank(message = "도서 제목은 필수입니다.")
        @Size(max = 200, message = "도서 제목은 200자 이하여야 합니다.")
        private String title;

        @NotBlank(message = "저자는 필수입니다.")
        @Size(max = 100, message = "저자는 100자 이하여야 합니다.")
        private String author;

        @NotBlank(message = "출판사는 필수입니다.")
        @Size(max = 100, message = "출판사는 100자 이하여야 합니다.")
        private String publisher;

        @NotNull(message = "출간일은 필수입니다.")
        private LocalDate publicationDate;

        @NotNull(message = "가격은 필수입니다.")
        @DecimalMin(value = "0.0", inclusive = false, message = "가격은 0보다 커야 합니다.")
        private BigDecimal price;

        @DecimalMin(value = "0.0", message = "할인율은 0 이상이어야 합니다.")
        @DecimalMax(value = "100.0", message = "할인율은 100 이하여야 합니다.")
        private BigDecimal discountRate;

        @Size(max = 2000, message = "도서 설명은 2000자 이하여야 합니다.")
        private String description;

        @Size(max = 500, message = "이미지 URL은 500자 이하여야 합니다.")
        private String imageUrl;

        @Size(max = 500, message = "미리보기 URL은 500자 이하여야 합니다.")
        private String previewUrl;

        @Min(value = 1, message = "페이지 수는 1 이상이어야 합니다.")
        private Integer pageCount;

        @Size(max = 50, message = "도서 크기는 50자 이하여야 합니다.")
        private String bookSize;

        @Min(value = 1, message = "무게는 1 이상이어야 합니다.")
        private Integer weight;

        @Min(value = 0, message = "재고 수량은 0 이상이어야 합니다.")
        private Integer stockQuantity;

        private Book.BookStatus status;

        @NotNull(message = "카테고리는 필수입니다.")
        private Long categoryId;
    }
}

