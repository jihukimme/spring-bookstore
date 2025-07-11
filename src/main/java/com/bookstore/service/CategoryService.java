package com.bookstore.service;

import com.bookstore.dto.CategoryDto;
import com.bookstore.entity.Category;
import com.bookstore.exception.EntityNotFoundException;
import com.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryDto.Response createCategory(CategoryDto.Request request) {
        log.info("카테고리 생성 시작: {}", request.getName());

        Category parent = null;
        if (request.getParentId() != null) {
            parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new EntityNotFoundException("부모 카테고리", request.getParentId()));
        }

        Category category = request.toEntity(parent);
        Category savedCategory = categoryRepository.save(category);

        log.info("카테고리 생성 완료: {}", savedCategory.getName());
        return CategoryDto.Response.from(savedCategory);
    }

    public CategoryDto.Response getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("카테고리", id));
        return CategoryDto.Response.from(category);
    }

    @Transactional
    public CategoryDto.Response updateCategory(Long id, CategoryDto.UpdateRequest request) {
        log.info("카테고리 수정 시작: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("카테고리", id));

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : category.getSortOrder());
        category.setIsActive(request.getIsActive() != null ? request.getIsActive() : category.getIsActive());

        Category updatedCategory = categoryRepository.save(category);
        log.info("카테고리 수정 완료: {}", updatedCategory.getName());

        return CategoryDto.Response.from(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        log.info("카테고리 삭제 시작: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("카테고리", id));

        // 자식 카테고리가 있는지 확인
        if (!category.getChildren().isEmpty()) {
            throw new IllegalStateException("하위 카테고리가 존재하여 삭제할 수 없습니다.");
        }

        // 해당 카테고리에 속한 도서가 있는지 확인
        if (!category.getBooks().isEmpty()) {
            throw new IllegalStateException("해당 카테고리에 속한 도서가 존재하여 삭제할 수 없습니다.");
        }

        categoryRepository.delete(category);
        log.info("카테고리 삭제 완료: {}", category.getName());
    }

    // 최상위 카테고리 조회 (대분류)
    public List<CategoryDto.Response> getTopLevelCategories() {
        log.info("최상위 카테고리 조회");

        List<Category> categories = categoryRepository.findTopLevelCategories();
        return categories.stream()
                .map(CategoryDto.Response::from)
                .collect(Collectors.toList());
    }

    // 레벨별 카테고리 조회
    public List<CategoryDto.Response> getCategoriesByLevel(Integer level) {
        log.info("레벨별 카테고리 조회: level={}", level);

        List<Category> categories = categoryRepository.findByLevelAndIsActiveOrderBySortOrder(level, true);
        return categories.stream()
                .map(CategoryDto.Response::fromWithoutChildren)
                .collect(Collectors.toList());
    }

    // 부모 카테고리의 자식 카테고리 조회
    public List<CategoryDto.Response> getChildCategories(Long parentId) {
        log.info("자식 카테고리 조회: parentId={}", parentId);

        Category parent = categoryRepository.findById(parentId)
                .orElseThrow(() -> new EntityNotFoundException("카테고리", parentId));

        List<Category> children = categoryRepository.findByParentAndIsActiveOrderBySortOrder(parent, true);
        return children.stream()
                .map(CategoryDto.Response::fromWithoutChildren)
                .collect(Collectors.toList());
    }

    // 모든 활성 카테고리 조회
    public List<CategoryDto.Response> getAllActiveCategories() {
        log.info("모든 활성 카테고리 조회");

        List<Category> categories = categoryRepository.findByIsActiveTrueOrderBySortOrder();
        return categories.stream()
                .map(CategoryDto.Response::fromWithoutChildren)
                .collect(Collectors.toList());
    }

    // 카테고리 경로 조회 (breadcrumb용)
    public List<CategoryDto.Response> getCategoryPath(Long categoryId) {
        log.info("카테고리 경로 조회: categoryId={}", categoryId);

        List<Category> path = categoryRepository.findCategoryPath(categoryId);
        return path.stream()
                .map(CategoryDto.Response::fromWithoutChildren)
                .collect(Collectors.toList());
    }

    // 카테고리 트리 구조 조회 (계층형)
    public List<CategoryDto.Response> getCategoryTree() {
        log.info("카테고리 트리 구조 조회");

        List<Category> topCategories = categoryRepository.findTopLevelCategories();
        return topCategories.stream()
                .map(this::buildCategoryTree)
                .collect(Collectors.toList());
    }

    private CategoryDto.Response buildCategoryTree(Category category) {
        CategoryDto.Response response = CategoryDto.Response.fromWithoutChildren(category);
        
        List<CategoryDto.Response> children = category.getChildren().stream()
                .filter(Category::getIsActive)
                .map(this::buildCategoryTree)
                .collect(Collectors.toList());
        
        response.setChildren(children);
        return response;
    }

    @Transactional
    public void updateCategoryStatus(Long id, boolean isActive) {
        log.info("카테고리 상태 변경: id={}, isActive={}", id, isActive);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("카테고리", id));

        category.setIsActive(isActive);
        categoryRepository.save(category);
    }

    // AdminViewController에서 사용하는 메서드
    public List<CategoryDto.Response> getAllCategories() {
        log.info("모든 카테고리 조회");
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .map(CategoryDto.Response::from)
                .collect(Collectors.toList());
    }
}

