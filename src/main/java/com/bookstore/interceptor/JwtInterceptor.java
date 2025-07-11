package com.bookstore.interceptor;

import com.bookstore.annotation.AdminOnly;
import com.bookstore.annotation.PublicAccess;
import com.bookstore.util.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();
        log.debug("JWT 인터셉터 실행: {}", requestURI);

        // HandlerMethod가 아닌 경우 통과
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 공개 접근 어노테이션이 있는 경우 통과
        if (hasPublicAccess(handlerMethod)) {
            log.debug("공개 접근 허용: {}", requestURI);
            return true;
        }

        // 토큰 추출
        String token = extractToken(request);
        if (token == null) {
            log.warn("토큰이 없음: {}", requestURI);
            handleUnauthorized(request, response);
            return false;
        }

        // 토큰 유효성 검증
        if (!jwtUtil.isTokenValid(token)) {
            log.warn("유효하지 않은 토큰: {}", requestURI);
            handleUnauthorized(request, response);
            return false;
        }

        try {
            // 토큰에서 사용자 정보 추출
            String username = jwtUtil.getUsernameFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);
            Long userIdLong = jwtUtil.getUserIdLongFromToken(token);

            // 관리자 전용 어노테이션 확인
            if (hasAdminOnly(handlerMethod) && !"ADMIN".equals(role)) {
                log.warn("관리자 권한 필요: {} (사용자: {}, 역할: {})", requestURI, username, role);
                handleForbidden(request, response);
                return false;
            }

            // 사용자 정보를 request attribute에 저장
            request.setAttribute("userId", username);
            request.setAttribute("userRole", role);
            request.setAttribute("userIdLong", userIdLong);

            log.debug("인증 성공: {} (사용자: {}, 역할: {})", requestURI, username, role);
            return true;

        } catch (Exception e) {
            log.error("토큰 처리 중 오류: {}", e.getMessage());
            handleUnauthorized(request, response);
            return false;
        }
    }

    private String extractToken(HttpServletRequest request) {
        // Authorization 헤더에서 토큰 추출
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        // 쿠키에서 토큰 추출
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }

    private boolean hasPublicAccess(HandlerMethod handlerMethod) {
        return handlerMethod.hasMethodAnnotation(PublicAccess.class) ||
               handlerMethod.getBeanType().isAnnotationPresent(PublicAccess.class);
    }

    private boolean hasAdminOnly(HandlerMethod handlerMethod) {
        return handlerMethod.hasMethodAnnotation(AdminOnly.class) ||
               handlerMethod.getBeanType().isAnnotationPresent(AdminOnly.class);
    }

    private void handleUnauthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String requestURI = request.getRequestURI();
        
        if (isApiRequest(requestURI)) {
            // API 요청인 경우 JSON 응답
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"인증이 필요합니다.\"}");
        } else {
            // 웹 페이지 요청인 경우 로그인 페이지로 리다이렉트
            response.sendRedirect("/login?returnUrl=" + requestURI);
        }
    }

    private void handleForbidden(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String requestURI = request.getRequestURI();
        
        if (isApiRequest(requestURI)) {
            // API 요청인 경우 JSON 응답
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"Forbidden\",\"message\":\"접근 권한이 없습니다.\"}");
        } else {
            // 웹 페이지 요청인 경우 403 에러 페이지로 리다이렉트
            response.sendRedirect("/error/403");
        }
    }

    private boolean isApiRequest(String requestURI) {
        return requestURI.startsWith("/api/");
    }
}

