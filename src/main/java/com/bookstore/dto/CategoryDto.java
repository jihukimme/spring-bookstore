package com.bookstore.dto;

import com.bookstore.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class CategoryDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "카테고리명은 필수입니다.")
        @Size(max = 100, message = "카테고리명은 100자 이하여야 합니다.")
        private String name;

        @Size(max = 500, message = "설명은 500자 이하여야 합니다.")
        private String description;

        @NotNull(message = "레벨은 필수입니다.")
        private Integer level;

        private Long parentId;
        private Integer sortOrder;
        private Boolean isActive;

        public Category toEntity(Category parent) {
            return Category.builder()
                    .name(name)
                    .description(description)
                    .level(level)
                    .parent(parent)
                    .sortOrder(sortOrder != null ? sortOrder : 0)
                    .isActive(isActive != null ? isActive : true)
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private Integer level;
        private Long parentId;
        private String parentName;
        private List<Response> children;
        private Integer sortOrder;
        private Boolean isActive;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static Response from(Category category) {
            return Response.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .description(category.getDescription())
                    .level(category.getLevel())
                    .parentId(category.getParent() != null ? category.getParent().getId() : null)
                    .parentName(category.getParent() != null ? category.getParent().getName() : null)
                    .children(category.getChildren() != null ? 
                            category.getChildren().stream()
                                    .map(Response::from)
                                    .collect(Collectors.toList()) : null)
                    .sortOrder(category.getSortOrder())
                    .isActive(category.getIsActive())
                    .createdAt(category.getCreatedAt())
                    .updatedAt(category.getUpdatedAt())
                    .build();
        }

        public static Response fromWithoutChildren(Category category) {
            return Response.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .description(category.getDescription())
                    .level(category.getLevel())
                    .parentId(category.getParent() != null ? category.getParent().getId() : null)
                    .parentName(category.getParent() != null ? category.getParent().getName() : null)
                    .sortOrder(category.getSortOrder())
                    .isActive(category.getIsActive())
                    .createdAt(category.getCreatedAt())
                    .updatedAt(category.getUpdatedAt())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @NotBlank(message = "카테고리명은 필수입니다.")
        @Size(max = 100, message = "카테고리명은 100자 이하여야 합니다.")
        private String name;

        @Size(max = 500, message = "설명은 500자 이하여야 합니다.")
        private String description;

        private Integer sortOrder;
        private Boolean isActive;
    }
}

