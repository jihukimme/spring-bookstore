// JWT 토큰 관리 유틸리티
class AuthManager {
    constructor() {
        this.tokenKey = 'bookstore_token';
        this.userKey = 'bookstore_user';
    }

    // 토큰 저장
    setToken(token) {
        localStorage.setItem(this.tokenKey, token);
    }

    // 토큰 조회
    getToken() {
        return localStorage.getItem(this.tokenKey);
    }

    // 토큰 삭제
    removeToken() {
        localStorage.removeItem(this.tokenKey);
        localStorage.removeItem(this.userKey);
    }

    // 사용자 정보 저장
    setUser(user) {
        localStorage.setItem(this.userKey, JSON.stringify(user));
    }

    // 사용자 정보 조회
    getUser() {
        const userStr = localStorage.getItem(this.userKey);
        return userStr ? JSON.parse(userStr) : null;
    }

    // 로그인 상태 확인
    isLoggedIn() {
        const token = this.getToken();
        if (!token) return false;

        try {
            // JWT 토큰의 만료 시간 확인 (간단한 체크)
            const payload = JSON.parse(atob(token.split('.')[1]));
            const currentTime = Date.now() / 1000;
            return payload.exp > currentTime;
        } catch (e) {
            return false;
        }
    }

    // 관리자 권한 확인
    isAdmin() {
        const user = this.getUser();
        return user && user.role === 'ADMIN';
    }

    // Authorization 헤더 생성
    getAuthHeader() {
        const token = this.getToken();
        return token ? `Bearer ${token}` : null;
    }

    // API 요청 시 자동으로 토큰 포함
    async apiRequest(url, options = {}) {
        const authHeader = this.getAuthHeader();
        
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json',
                ...(authHeader && { 'Authorization': authHeader })
            }
        };

        const mergedOptions = {
            ...defaultOptions,
            ...options,
            headers: {
                ...defaultOptions.headers,
                ...options.headers
            }
        };

        try {
            const response = await fetch(url, mergedOptions);
            
            // 401 에러 시 로그아웃 처리
            if (response.status === 401) {
                this.logout();
                window.location.href = '/login';
                return null;
            }

            return response;
        } catch (error) {
            console.error('API 요청 실패:', error);
            throw error;
        }
    }

    // 로그인
    async login(userId, password) {
        try {
            const response = await fetch('/api/auth/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ userId, password })
            });

            const data = await response.json();

            if (data.success) {
                this.setToken(data.token);
                this.setUser(data.user);
                return { success: true, user: data.user };
            } else {
                return { success: false, message: data.message };
            }
        } catch (error) {
            console.error('로그인 실패:', error);
            return { success: false, message: '로그인 중 오류가 발생했습니다.' };
        }
    }

    // 로그아웃
    async logout() {
        try {
            // 서버에 로그아웃 요청
            await this.apiRequest('/api/auth/logout', { method: 'POST' });
        } catch (error) {
            console.error('로그아웃 요청 실패:', error);
        } finally {
            // 로컬 스토리지 정리
            this.removeToken();
            window.location.href = '/';
        }
    }

    // 토큰 갱신
    async refreshToken() {
        try {
            const response = await this.apiRequest('/api/auth/refresh', { method: 'POST' });
            
            if (response && response.ok) {
                const data = await response.json();
                if (data.success) {
                    this.setToken(data.token);
                    return true;
                }
            }
            return false;
        } catch (error) {
            console.error('토큰 갱신 실패:', error);
            return false;
        }
    }
}

// 전역 AuthManager 인스턴스
const authManager = new AuthManager();

// 페이지 로드 시 인증 상태 확인
document.addEventListener('DOMContentLoaded', function() {
    updateAuthUI();
});

// 인증 상태에 따른 UI 업데이트
function updateAuthUI() {
    const isLoggedIn = authManager.isLoggedIn();
    const user = authManager.getUser();
    
    // 로그인/로그아웃 버튼 토글
    const loginBtn = document.getElementById('loginBtn');
    const logoutBtn = document.getElementById('logoutBtn');
    const userInfo = document.getElementById('userInfo');
    
    if (isLoggedIn && user) {
        if (loginBtn) loginBtn.style.display = 'none';
        if (logoutBtn) logoutBtn.style.display = 'block';
        if (userInfo) {
            userInfo.style.display = 'block';
            userInfo.textContent = `${user.name}님 환영합니다!`;
        }
        
        // 관리자 메뉴 표시
        const adminMenu = document.getElementById('adminMenu');
        if (adminMenu && authManager.isAdmin()) {
            adminMenu.style.display = 'block';
        }
    } else {
        if (loginBtn) loginBtn.style.display = 'block';
        if (logoutBtn) logoutBtn.style.display = 'none';
        if (userInfo) userInfo.style.display = 'none';
        
        const adminMenu = document.getElementById('adminMenu');
        if (adminMenu) adminMenu.style.display = 'none';
    }
}

// 로그아웃 버튼 이벤트
document.addEventListener('click', function(e) {
    if (e.target.id === 'logoutBtn') {
        e.preventDefault();
        authManager.logout();
    }
});

// 관리자 페이지 접근 제한
function checkAdminAccess() {
    if (!authManager.isAdmin()) {
        alert('관리자 권한이 필요합니다.');
        window.location.href = '/';
        return false;
    }
    return true;
}

// 로그인 필요 페이지 접근 제한
function requireLogin() {
    if (!authManager.isLoggedIn()) {
        alert('로그인이 필요합니다.');
        window.location.href = '/login';
        return false;
    }
    return true;
}

