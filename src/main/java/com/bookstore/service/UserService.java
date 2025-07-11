package com.bookstore.service;

import com.bookstore.dto.PageRequestDto;
import com.bookstore.dto.PageResponseDto;
import com.bookstore.dto.UserDto;
import com.bookstore.entity.User;
import com.bookstore.exception.DuplicateEntityException;
import com.bookstore.exception.EntityNotFoundException;
import com.bookstore.exception.UnauthorizedException;
import com.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserDto.Response registerUser(UserDto.Request request) {
        log.info("사용자 등록 시작: {}", request.getUserId());

        // 중복 검사
        if (userRepository.existsByUserId(request.getUserId())) {
            throw new DuplicateEntityException("사용자", "사용자 ID", request.getUserId());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEntityException("사용자", "이메일", request.getEmail());
        }

        // 비밀번호 암호화
        User user = request.toEntity();
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        log.info("사용자 등록 완료: {}", savedUser.getUserId());

        return UserDto.Response.from(savedUser);
    }

    public UserDto.Response getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("사용자", id));
        return UserDto.Response.from(user);
    }

    public UserDto.Response getUserByUserId(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자를 찾을 수 없습니다: " + userId));
        return UserDto.Response.from(user);
    }

    public boolean checkUserIdDuplicate(String userId) {
        return userRepository.existsByUserId(userId);
    }

    public boolean checkEmailDuplicate(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public UserDto.Response updateUser(Long id, UserDto.UpdateRequest request) {
        log.info("사용자 정보 수정 시작: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("사용자", id));

        // 이메일 중복 검사 (본인 제외)
        if (!user.getEmail().equals(request.getEmail()) && 
            userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEntityException("사용자", "이메일", request.getEmail());
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        User updatedUser = userRepository.save(user);
        log.info("사용자 정보 수정 완료: {}", updatedUser.getUserId());

        return UserDto.Response.from(updatedUser);
    }

    @Transactional
    public void changePassword(Long id, UserDto.PasswordChangeRequest request) {
        log.info("비밀번호 변경 시작: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("사용자", id));

        // 현재 비밀번호 확인
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }

        // 새 비밀번호 확인
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("새 비밀번호가 일치하지 않습니다.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("비밀번호 변경 완료: {}", user.getUserId());
    }

    @Transactional
    public void updateLastLoginTime(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자를 찾을 수 없습니다: " + userId));
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
    }

    // 관리자용 회원 목록 조회
    public PageResponseDto<UserDto.Response> getUsers(PageRequestDto pageRequest, UserDto.SearchRequest searchRequest) {
        log.info("회원 목록 조회: page={}, size={}", pageRequest.getPage(), pageRequest.getSize());

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if (pageRequest.getSortBy() != null) {
            Sort.Direction direction = "desc".equalsIgnoreCase(pageRequest.getSortDirection()) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
            sort = Sort.by(direction, pageRequest.getSortBy());
        }

        Page<User> userPage = userRepository.findUsersWithFilters(
                searchRequest != null ? searchRequest.getUserId() : null,
                searchRequest != null ? searchRequest.getStatus() : null,
                searchRequest != null ? searchRequest.getEmail() : null,
                searchRequest != null ? searchRequest.getName() : null,
                searchRequest != null ? searchRequest.getGrade() : null,
                searchRequest != null ? searchRequest.getStartDate() : null,
                searchRequest != null ? searchRequest.getEndDate() : null,
                pageRequest.getPageable(sort)
        );

        Page<UserDto.Response> responsePage = userPage.map(UserDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    @Transactional
    public void updateUserStatus(Long id, User.UserStatus status) {
        log.info("회원 상태 변경: id={}, status={}", id, status);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("사용자", id));
        user.setStatus(status);
        userRepository.save(user);
    }

    @Transactional
    public void updateUserGrade(Long id, User.UserGrade grade) {
        log.info("회원 등급 변경: id={}, grade={}", id, grade);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("사용자", id));
        user.setGrade(grade);
        userRepository.save(user);
    }

    // AdminViewController에서 사용하는 메서드
    public Long getTotalUserCount() {
        return userRepository.count();
    }

    // 사용자 인증 메서드 (비밀번호 검증 포함)
    @Transactional(readOnly = true)
    public UserDto.Response authenticateUser(String userId, String password) {
        log.info("사용자 인증 시도: {}", userId);
        
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("사용자", userId));
        
        // 비밀번호 검증
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("비밀번호가 일치하지 않습니다.");
        }
        
        // 계정 상태 확인
        if (user.getStatus() == User.UserStatus.INACTIVE) {
            throw new UnauthorizedException("비활성화된 계정입니다.");
        }
        
        if (user.getStatus() == User.UserStatus.WITHDRAWN) {
            throw new UnauthorizedException("탈퇴한 계정입니다.");
        }
        
        if (user.getStatus() == User.UserStatus.DORMANT) {
            throw new UnauthorizedException("휴면 계정입니다.");
        }
        
        return UserDto.Response.from(user);
    }
}

