package com.bookstore.repository;

import com.bookstore.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserId(String userId);

    Optional<User> findByEmail(String email);

    boolean existsByUserId(String userId);

    boolean existsByEmail(String email);

    // 관리자용 회원 검색
    @Query("SELECT u FROM User u WHERE " +
           "(:userId IS NULL OR u.userId LIKE %:userId%) AND " +
           "(:status IS NULL OR u.status = :status) AND " +
           "(:email IS NULL OR u.email LIKE %:email%) AND " +
           "(:name IS NULL OR u.name LIKE %:name%) AND " +
           "(:grade IS NULL OR u.grade = :grade) AND " +
           "(:startDate IS NULL OR u.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR u.createdAt <= :endDate)")
    Page<User> findUsersWithFilters(
            @Param("userId") String userId,
            @Param("status") User.UserStatus status,
            @Param("email") String email,
            @Param("name") String name,
            @Param("grade") User.UserGrade grade,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    // 최근 가입한 회원 조회
    @Query("SELECT u FROM User u WHERE u.createdAt >= :date ORDER BY u.createdAt DESC")
    Page<User> findRecentUsers(@Param("date") LocalDateTime date, Pageable pageable);

    // 휴면 계정 조회
    @Query("SELECT u FROM User u WHERE u.lastLoginAt < :date OR u.lastLoginAt IS NULL")
    Page<User> findDormantUsers(@Param("date") LocalDateTime date, Pageable pageable);
}

