package com.bookstore.controller.api;

import com.bookstore.annotation.PublicAccess;
import com.bookstore.dto.UserDto;
import com.bookstore.service.UserService;
import com.bookstore.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@PublicAccess
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<UserDto.Response> register(@Valid @RequestBody UserDto.Request request) {
        log.info("회원가입 요청: {}", request.getUserId());
        UserDto.Response response = userService.registerUser(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody UserDto.LoginRequest request) {
        log.info("로그인 요청: {}", request.getUserId());
        
        try {
            // 사용자 인증 (비밀번호 검증 포함)
            UserDto.Response user = userService.authenticateUser(request.getUserId(), request.getPassword());
            
            // JWT 토큰 생성
            String token = jwtUtil.generateToken(user.getUserId(), user.getRole().name(), user.getId());
            
            // 마지막 로그인 시간 업데이트
            userService.updateLastLoginTime(request.getUserId());
            
            Map<String, Object> response = Map.of(
                "success", true,
                "message", "로그인 성공",
                "token", token,
                "user", Map.of(
                    "id", user.getId(),
                    "userId", user.getUserId(),
                    "name", user.getName(),
                    "email", user.getEmail(),
                    "role", user.getRole(),
                    "grade", user.getGrade()
                )
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("로그인 처리 중 오류 발생: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "아이디 또는 비밀번호가 일치하지 않습니다."
            ));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        log.info("로그아웃 요청");
        
        Map<String, String> response = Map.of(
            "success", "true",
            "message", "로그아웃 성공"
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-userid/{userId}")
    public ResponseEntity<Map<String, Boolean>> checkUserIdDuplicate(@PathVariable String userId) {
        log.info("사용자 ID 중복 확인: {}", userId);
        boolean isDuplicate = userService.checkUserIdDuplicate(userId);
        
        Map<String, Boolean> response = Map.of("isDuplicate", isDuplicate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-email/{email}")
    public ResponseEntity<Map<String, Boolean>> checkEmailDuplicate(@PathVariable String email) {
        log.info("이메일 중복 확인: {}", email);
        boolean isDuplicate = userService.checkEmailDuplicate(email);
        
        Map<String, Boolean> response = Map.of("isDuplicate", isDuplicate);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "유효하지 않은 토큰입니다."
                ));
            }

            String token = authHeader.substring(7);
            String newToken = jwtUtil.refreshToken(token);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "token", newToken,
                "message", "토큰이 갱신되었습니다."
            ));

        } catch (Exception e) {
            log.error("토큰 갱신 실패: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "토큰 갱신에 실패했습니다."
            ));
        }
    }
}

