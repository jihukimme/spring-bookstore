package com.bookstore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Arrays;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageRequestDto {

    @Builder.Default
    private int page = 1;

    @Builder.Default
    private int size = 30;

    private String sortBy;
    private String sortDirection;
    
    // DAO에서 사용하는 sort 필드들
    private List<String> sort;

    public Pageable getPageable() {
        int pageIndex = Math.max(page - 1, 0);
        
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
            return PageRequest.of(pageIndex, size, Sort.by(direction, sortBy));
        }
        
        return PageRequest.of(pageIndex, size);
    }

    public Pageable getPageable(Sort sort) {
        int pageIndex = Math.max(page - 1, 0);
        return PageRequest.of(pageIndex, size, sort);
    }

    // 페이지 크기 유효성 검사
    public void setSize(int size) {
        this.size = (size <= 0 || size > 100) ? 30 : size;
    }
    
    // DAO에서 사용하는 sort 필드 getter
    public List<String> getSort() {
        if (sort != null && !sort.isEmpty()) {
            return sort;
        }
        
        // sortBy가 있으면 List로 변환
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            return Arrays.asList(sortBy);
        }
        
        return null;
    }
}

