# 온라인 서점 사이트

Spring Boot + JPA + MySQL을 사용하여 구현한 온라인 서점 사이트입니다.

## 🚀 주요 기능

### 관리자 기능
- **상품 관리**: 도서 등록, 수정, 삭제, 조회 (30/50/100개 단위 페이징)
- **검색 및 정렬**: 책이름, 출판사, 저자, 재고수량, 판매상태, 등록일 범위 검색
- **주문 관리**: 주문 목록 조회, 상세보기, 상태 변경
- **회원 관리**: 회원 목록 조회, 상세보기, 상태/등급 관리
- **재고 관리**: 재고 수량 관리, 재고 부족 알림

### 사용자 기능
- **회원가입/로그인**: 사용자 인증 및 권한 관리
- **도서 조회**: 카테고리별, 검색, 베스트셀러, 신간, 추천 도서
- **장바구니**: 상품 담기, 수량 변경, 선택 삭제
- **주문/결제**: 주문 생성, 결제, 주문 내역 조회, 주문 취소
- **리뷰**: 구매한 상품에 대한 리뷰 작성

## 🛠 기술 스택

- **Backend**: Spring Boot 3.x, Spring Data JPA, Spring Security
- **Database**: MySQL 8.0
- **Frontend**: Thymeleaf, Bootstrap 5, HTML/CSS/JavaScript
- **Build Tool**: Gradle
- **Java Version**: 17

## 📁 프로젝트 구조

```
bookstore/
├── src/
│   ├── main/
│   │   ├── java/com/bookstore/
│   │   │   ├── entity/          # JPA 엔티티
│   │   │   ├── repository/      # 데이터 접근 계층
│   │   │   ├── service/         # 비즈니스 로직
│   │   │   ├── controller/      # 웹 컨트롤러
│   │   │   ├── dto/             # 데이터 전송 객체
│   │   │   ├── config/          # 설정 클래스
│   │   │   ├── security/        # 보안 설정
│   │   │   ├── exception/       # 예외 처리
│   │   │   └── util/            # 유틸리티
│   │   └── resources/
│   │       ├── templates/       # Thymeleaf 템플릿
│   │       ├── static/          # 정적 리소스
│   │       ├── application.yml  # 애플리케이션 설정
│   │       └── data.sql         # 샘플 데이터
│   └── test/                    # 테스트 코드
├── build.gradle                # Gradle 빌드 설정
└── README.md
```

## 🗄 데이터베이스 설계

### 주요 엔티티
- **User**: 사용자 정보 (회원, 관리자)
- **Book**: 도서 정보
- **Category**: 카테고리 (계층형 구조)
- **Order**: 주문 정보
- **OrderItem**: 주문 상품
- **CartItem**: 장바구니 아이템
- **Review**: 상품 리뷰
- **SearchKeyword**: 검색 키워드 통계

## 🚀 실행 방법

### 1. 사전 요구사항
- Java 17 이상
- MySQL 8.0
- Gradle

### 2. 데이터베이스 설정
```sql
CREATE DATABASE bookstore;
CREATE USER 'bookstore'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON bookstore.* TO 'bookstore'@'localhost';
FLUSH PRIVILEGES;
```

### 3. 애플리케이션 실행
```bash
# 프로젝트 클론 후
cd bookstore

# 빌드
./gradlew build

# 실행
./gradlew bootRun
```

### 4. 접속
- 메인 페이지: http://localhost:8080
- 관리자 페이지: http://localhost:8080/admin

## 👤 기본 계정

### 관리자
- ID: admin
- Password: password123

### 일반 사용자
- ID: user1
- Password: password123

## 📋 주요 API 엔드포인트

### 인증
- `POST /api/auth/register` - 회원가입
- `POST /api/auth/login` - 로그인
- `POST /api/auth/logout` - 로그아웃

### 도서
- `GET /api/books` - 도서 목록
- `GET /api/books/{id}` - 도서 상세
- `GET /api/books/search` - 도서 검색
- `GET /api/books/bestsellers` - 베스트셀러

### 장바구니
- `POST /api/cart` - 장바구니 추가
- `GET /api/cart` - 장바구니 조회
- `PUT /api/cart/{id}` - 수량 변경
- `DELETE /api/cart/{id}` - 아이템 삭제

### 주문
- `POST /api/orders` - 주문 생성
- `GET /api/orders` - 주문 목록
- `GET /api/orders/{id}` - 주문 상세
- `POST /api/orders/{id}/cancel` - 주문 취소

### 관리자
- `GET /api/admin/books` - 도서 관리
- `GET /api/admin/orders` - 주문 관리
- `GET /api/admin/users` - 회원 관리

## 🎨 화면 구성

### 사용자 화면
- 메인 페이지: 베스트셀러, 신간, 추천 도서
- 도서 목록: 카테고리별, 검색 결과
- 도서 상세: 상품 정보, 리뷰, 장바구니 담기
- 장바구니: 선택 상품, 수량 변경, 주문하기
- 마이페이지: 주문 내역, 회원 정보 수정

### 관리자 화면
- 대시보드: 주요 통계 정보
- 도서 관리: 등록, 수정, 재고 관리
- 주문 관리: 주문 처리, 상태 변경
- 회원 관리: 회원 정보, 등급 관리

## 🔧 주요 특징

### 클린 아키텍처
- MVC 패턴 적용
- 계층별 역할 분리
- 의존성 주입 활용

### 실무 수준 코드
- 예외 처리 및 검증
- 로깅 및 모니터링
- 페이징 및 정렬
- 트랜잭션 관리

### 보안
- Spring Security 적용
- 비밀번호 암호화
- 권한 기반 접근 제어

### 성능 최적화
- JPA 연관관계 최적화
- 쿼리 최적화
- 캐싱 적용 가능

## 📝 개발 노트

### 구현된 기능
✅ 프로젝트 구조 설계 및 기본 설정
✅ 데이터베이스 설계 및 엔티티 모델링
✅ 핵심 비즈니스 로직 및 서비스 계층
✅ 관리자 기능 (상품, 주문, 회원, 재고 관리)
✅ 사용자 기능 (회원가입, 로그인, 상품조회, 장바구니)
✅ 프론트엔드 화면 구현
✅ 샘플 데이터 생성

### 추가 개발 필요 사항
- 일부 컴파일 에러 수정 (엔티티 setter 메서드 등)
- Spring Security 설정 완료
- 결제 시스템 연동 (카카오페이 등)
- 파일 업로드 기능
- 이메일 알림 기능
- 검색 최적화 (Elasticsearch)
