package com.bookstore.dto;

import com.bookstore.entity.Review;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class ReviewDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotNull(message = "도서 ID는 필수입니다.")
        private Long bookId;

        @NotNull(message = "평점은 필수입니다.")
        @Min(value = 1, message = "평점은 1점 이상이어야 합니다.")
        @Max(value = 5, message = "평점은 5점 이하여야 합니다.")
        private Integer rating;

        @Size(max = 200, message = "제목은 200자 이하여야 합니다.")
        private String title;

        @NotBlank(message = "리뷰 내용은 필수입니다.")
        @Size(max = 2000, message = "리뷰 내용은 2000자 이하여야 합니다.")
        private String content;

        private Boolean isRecommended;

        public Review toEntity() {
            return Review.builder()
                    .rating(rating)
                    .title(title)
                    .content(content)
                    .isRecommended(isRecommended != null ? isRecommended : true)
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private UserDto.Response user;
        private BookDto.Response book;
        private Integer rating;
        private String title;
        private String content;
        private Boolean isRecommended;
        private Integer helpfulCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response from(Review review) {
            return Response.builder()
                    .id(review.getId())
                    .user(review.getUser() != null ? UserDto.Response.from(review.getUser()) : null)
                    .book(review.getBook() != null ? BookDto.Response.from(review.getBook()) : null)
                    .rating(review.getRating())
                    .title(review.getTitle())
                    .content(review.getContent())
                    .isRecommended(review.getIsRecommended())
                    .helpfulCount(review.getHelpfulCount())
                    .createdAt(review.getCreatedAt())
                    .updatedAt(review.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @NotNull(message = "평점은 필수입니다.")
        @Min(value = 1, message = "평점은 1점 이상이어야 합니다.")
        @Max(value = 5, message = "평점은 5점 이하여야 합니다.")
        private Integer rating;

        @Size(max = 200, message = "제목은 200자 이하여야 합니다.")
        private String title;

        @NotBlank(message = "리뷰 내용은 필수입니다.")
        @Size(max = 2000, message = "리뷰 내용은 2000자 이하여야 합니다.")
        private String content;

        private Boolean isRecommended;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {
        private Double averageRating;
        private Long totalReviews;
        private Long fiveStarCount;
        private Long fourStarCount;
        private Long threeStarCount;
        private Long twoStarCount;
        private Long oneStarCount;
    }
}

