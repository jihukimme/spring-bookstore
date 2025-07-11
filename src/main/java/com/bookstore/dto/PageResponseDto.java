package com.bookstore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponseDto<T> {

    private List<T> content;
    private int totalPages;
    private long totalElements;
    private int page; // 현재 페이지 (1부터 시작)
    private int size;
    private boolean first;
    private boolean last;
    private boolean hasNext;
    private boolean hasPrevious;
    private List<Integer> pageNumbers;

    public PageResponseDto(Page<T> pageData) {
        this.content = pageData.getContent();
        this.totalPages = pageData.getTotalPages();
        this.totalElements = pageData.getTotalElements();
        this.page = pageData.getNumber() + 1; // 1부터 시작
        this.size = pageData.getSize();
        this.first = pageData.isFirst();
        this.last = pageData.isLast();
        this.hasNext = pageData.hasNext();
        this.hasPrevious = pageData.hasPrevious();
        
        // 페이지 번호 리스트 생성 (현재 페이지 기준 앞뒤 5개씩)
        int start = Math.max(1, this.page - 5);
        int end = Math.min(totalPages, this.page + 5);
        
        if (totalPages > 0) {
            this.pageNumbers = IntStream.rangeClosed(start, end)
                    .boxed()
                    .collect(Collectors.toList());
        } else {
            this.pageNumbers = List.of();
        }
    }

    // 빌더 패턴을 위한 정적 메서드
    public static <T> PageResponseDtoBuilder<T> builder() {
        return new PageResponseDtoBuilder<T>();
    }

    // 빌더 클래스
    public static class PageResponseDtoBuilder<T> {
        private List<T> content;
        private int totalPages;
        private long totalElements;
        private int page;
        private int size;

        public PageResponseDtoBuilder<T> content(List<T> content) {
            this.content = content;
            return this;
        }

        public PageResponseDtoBuilder<T> totalPages(int totalPages) {
            this.totalPages = totalPages;
            return this;
        }

        public PageResponseDtoBuilder<T> totalElements(long totalElements) {
            this.totalElements = totalElements;
            return this;
        }

        public PageResponseDtoBuilder<T> page(int page) {
            this.page = page;
            return this;
        }

        public PageResponseDtoBuilder<T> size(int size) {
            this.size = size;
            return this;
        }

        public PageResponseDto<T> build() {
            PageResponseDto<T> result = new PageResponseDto<>();
            result.content = this.content;
            result.totalPages = this.totalPages;
            result.totalElements = this.totalElements;
            result.page = this.page;
            result.size = this.size;
            result.first = this.page == 1;
            result.last = this.page == this.totalPages;
            result.hasNext = this.page < this.totalPages;
            result.hasPrevious = this.page > 1;

            // 페이지 번호 리스트 생성
            int start = Math.max(1, this.page - 5);
            int end = Math.min(this.totalPages, this.page + 5);
            
            if (this.totalPages > 0) {
                result.pageNumbers = IntStream.rangeClosed(start, end)
                        .boxed()
                        .collect(Collectors.toList());
            } else {
                result.pageNumbers = List.of();
            }

            return result;
        }
    }
}

