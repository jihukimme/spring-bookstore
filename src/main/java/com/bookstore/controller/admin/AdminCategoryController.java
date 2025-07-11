package com.bookstore.controller.admin;

import com.bookstore.dto.CategoryDto;
import com.bookstore.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryDto.Response> createCategory(@Valid @RequestBody CategoryDto.Request request) {
        log.info("카테고리 생성 요청: {}", request.getName());
        CategoryDto.Response response = categoryService.createCategory(request);
        return ResponseEntity.ok(response);
    }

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

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto.Response> getCategory(@PathVariable Long id) {
        log.info("카테고리 상세 조회 요청: id={}", id);
        CategoryDto.Response response = categoryService.getCategoryById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<List<CategoryDto.Response>> getCategoriesByLevel(@PathVariable Integer level) {
        log.info("레벨별 카테고리 조회 요청: level={}", level);
        List<CategoryDto.Response> response = categoryService.getCategoriesByLevel(level);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{parentId}/children")
    public ResponseEntity<List<CategoryDto.Response>> getChildCategories(@PathVariable Long parentId) {
        log.info("자식 카테고리 조회 요청: parentId={}", parentId);
        List<CategoryDto.Response> response = categoryService.getChildCategories(parentId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto.Response> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryDto.UpdateRequest request) {
        log.info("카테고리 수정 요청: id={}", id);
        CategoryDto.Response response = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        log.info("카테고리 삭제 요청: id={}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateCategoryStatus(
            @PathVariable Long id,
            @RequestParam boolean isActive) {
        log.info("카테고리 상태 변경 요청: id={}, isActive={}", id, isActive);
        categoryService.updateCategoryStatus(id, isActive);
        return ResponseEntity.ok().build();
    }
}

