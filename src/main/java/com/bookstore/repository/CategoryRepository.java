package com.bookstore.repository;

import com.bookstore.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // 레벨별 카테고리 조회
    List<Category> findByLevelAndIsActiveOrderBySortOrder(Integer level, Boolean isActive);

    // 부모 카테고리별 자식 카테고리 조회
    List<Category> findByParentAndIsActiveOrderBySortOrder(Category parent, Boolean isActive);

    // 최상위 카테고리 조회 (대분류)
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.isActive = true ORDER BY c.sortOrder")
    List<Category> findTopLevelCategories();

    // 카테고리 경로 조회 (부모 -> 자식 순서)
    @Query("SELECT c FROM Category c WHERE c.id = :categoryId OR c.parent.id = :categoryId OR c.parent.parent.id = :categoryId ORDER BY c.level")
    List<Category> findCategoryPath(@Param("categoryId") Long categoryId);

    // 활성 카테고리만 조회
    List<Category> findByIsActiveTrueOrderBySortOrder();
}

