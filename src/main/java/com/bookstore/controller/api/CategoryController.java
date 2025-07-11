package com.bookstore.controller.api;

import com.bookstore.dto.CategoryDto;
import com.bookstore.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryDto.Response>> getAllCategories() {
        log.info("전체 카테고리 조회 요청");
        List<CategoryDto.Response> response = categoryService.getAllActiveCategories();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tree")
    public ResponseEntity<List<CategoryDto.Response>> getCategoryTree() {
        log.info("카테고리 트리 조회 요청");
        List<CategoryDto.Response> response = categoryService.getCategoryTree();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/top")
    public ResponseEntity<List<CategoryDto.Response>> getTopLevelCategories() {
        log.info("최상위 카테고리 조회 요청");
        List<CategoryDto.Response> response = categoryService.getTopLevelCategories();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto.Response> getCategory(@PathVariable Long id) {
        log.info("카테고리 상세 조회 요청: id={}", id);
        CategoryDto.Response response = categoryService.getCategoryById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{parentId}/children")
    public ResponseEntity<List<CategoryDto.Response>> getChildCategories(@PathVariable Long parentId) {
        log.info("자식 카테고리 조회 요청: parentId={}", parentId);
        List<CategoryDto.Response> response = categoryService.getChildCategories(parentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/path")
    public ResponseEntity<List<CategoryDto.Response>> getCategoryPath(@PathVariable Long id) {
        log.info("카테고리 경로 조회 요청: id={}", id);
        List<CategoryDto.Response> response = categoryService.getCategoryPath(id);
        return ResponseEntity.ok(response);
    }
}

