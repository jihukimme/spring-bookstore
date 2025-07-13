# 온라인 서점 프로젝트 (Bookstore)

Spring Boot + JPA + MySQL + Docker 기반의 온라인 서점 프로젝트입니다.

## 🚀 주요 기능

### 관리자(Admin) 기능

- **도서 관리**
    - 도서 등록, 수정, 삭제, 상세/목록 조회
    - 재고 수정, 증가/감소, 재고 부족 도서 조회
    - ISBN으로 도서 조회
    - 페이징, 검색 및 정렬 지원
- **카테고리 관리**
    - 카테고리 생성, 수정, 삭제, 활성/비활성(상태) 변경
    - 전체/트리/레벨별/자식 카테고리 조회
- **주문 관리**
    - 주문 목록/상세 조회, 주문번호로 조회
    - 주문 상태 변경
- **회원 관리**
    - 회원 목록/상세 조회, 사용자ID로 조회
    - 회원 상태/등급 변경
    - 회원별 주문 내역 조회

### 사용자(User) 기능

- **회원가입/로그인/로그아웃**
    - JWT 기반 인증 및 권한 관리
    - ID/이메일 중복 확인, 비밀번호 변경
    - 토큰 갱신(Refresh)
- **도서 조회**
    - 전체/상세/검색/카테고리별/베스트셀러/신간/추천 도서 조회
    - 페이징 지원
- **장바구니**
    - 상품 담기, 수량 변경, 선택/개별/전체 삭제
    - 장바구니 조회, 담긴 상품 개수 조회
- **주문/결제**
    - 주문 생성, 내 주문 목록/상세 조회, 주문 취소
- **카테고리 조회**
    - 전체/트리/최상위/자식/경로 카테고리 조회
- **회원 정보**
    - 내 정보 조회/수정

## 🛠 기술 스택

- **Backend**: Spring Boot 3.x, Spring Data JPA, Spring Security
- **Database**: MySQL 8.0 (Docker)
- **Frontend**: Thymeleaf, Bootstrap 5, HTML/CSS/JavaScript
- **Build Tool**: Gradle
- **Java Version**: 17

## ⚙️ Docker 환경 구성

`.env` 파일을 프로젝트 루트에 생성하고 아래 내용을 작성하세요:
(편의를 위해 현재 `.env` 파일을 `.gitignore`에 명시하지 않았습니다)

```env
MYSQL_ROOT_PASSWORD=root
MYSQL_DATABASE=bookstore
MYSQL_USER=bookstore
MYSQL_PASSWORD=password
```

**MySQL 컨테이너 실행:**

```bash
docker-compose up -d
```

- **JDBC URL:** `jdbc:mysql://localhost:3307/bookstore`
- **User/Password:** `.env` 설정과 동일

## 📁 프로젝트 구조

```
bookstore/
├── src/
│   ├── main/
│   │   ├── java/com/bookstore/
│   │   │   ├── annotation/         # 커스텀 어노테이션
│   │   │   ├── config/             # 설정 클래스
│   │   │   ├── controller/
│   │   │   │   ├── admin/          # 관리자 API
│   │   │   │   ├── api/            # 사용자 API
│   │   │   │   └── view/           # Thymeleaf 뷰 컨트롤러
│   │   │   ├── dto/                # DTO 클래스
│   │   │   ├── entity/             # JPA 엔티티
│   │   │   ├── exception/          # 예외 처리
│   │   │   ├── interceptor/        # 인터셉터
│   │   │   ├── repository/         # JpaRepository
│   │   │   ├── security/           # Spring Security & JWT
│   │   │   ├── service/            # 비즈니스 로직
│   │   │   └── util/               # 공통 유틸리티
│   └── resources/
│       ├── application.yml         # 설정 파일
│       ├── data.sql                # 초기 데이터
│       ├── static/                 # 정적 리소스
│       └── templates/              # Thymeleaf 템플릿
├── build.gradle
├── docker-compose.yml
└── .env
```

## 🗄 주요 엔티티

- User, Book, Cart, CartItem
- Order, OrderItem, Review, Category, BaseEntity

## 📦 DTO 설계 방식

본 프로젝트의 DTO 클래스는 각 기능(도서, 주문, 사용자 등) 단위로 `Dto` 클래스를 분리하고, 그 내부에 요청(Request), 응답(Response), 검색(SearchRequest), 수정(UpdateRequest) 등을 위한 **inner class** 형태로 정의했습니다.

### ✅ Inner Class 형태 선택 이유

- **도메인 중심 구조**: `Book`, `User`, `Order` 등 도메인별로 관련된 DTO를 하나의 파일에 묶어 응집도를 높였습니다.
- **역할 분리 명확**: 요청/응답/검색/수정 등 역할별 클래스를 분리하여 직관적인 구조를 유지합니다.
- **클래스 네이밍 충돌 방지**: 전역적으로 `BookRequest`, `BookResponse` 등의 이름을 남발하지 않고 `BookDto.Request`, `BookDto.Response`처럼 도메인을 명시적으로 표현합니다.
- **관리와 유지보수 용이**: 하나의 DTO 파일에서 관련 로직을 함께 확인할 수 있어 개발 및 수정이 용이합니다.
- **코드 구조 단순화**: dto 패키지 내에 수십 개의 파일이 생기는 것을 방지하고 깔끔한 프로젝트 구조를 유지할 수 있습니다.

### 📘 예시: `BookDto`

```java
public class BookDto {

  @Data
  public static class Request {
    private String title;
    private String author;
    private BigDecimal price;
    private Long categoryId;
  }

  @Data
  public static class Response {
    private Long id;
    private String title;
    private String author;
    private BigDecimal price;
    private String categoryName;
  }
}
```

## 🧪 실행 방법 (로컬)

1. **Docker로 MySQL 실행**
    ```bash
    docker-compose up -d
    ```
2. **프로젝트 빌드 및 실행**
    ```bash
    ./gradlew build
    ./gradlew bootRun
    ```
3. **접속**
    - 사용자 페이지: [http://localhost:8080/](http://localhost:8080/)
    - 관리자 페이지: [http://localhost:8080/admin](http://localhost:8080/admin)

## 👤 기본 계정 정보

| 역할   | ID      | Password     |
|--------|---------|--------------|
| 관리자 | admin   | password123  |
| 사용자 | user1   | password123  |

## 🔐 보안

- JWT 기반 인증 및 권한 관리
- Spring Security 적용 (예정)
- 비밀번호 암호화 (BCrypt)
- API 접근 제어 (인증/인가)

## 📡 주요 API

> ✅ 실제 요청은 JWT 토큰 필요

### 인증/회원
- `POST /api/auth/register` : 회원가입
- `POST /api/auth/login` : 로그인
- `POST /api/auth/logout` : 로그아웃
- `GET /api/auth/check-userid/{userId}` : ID 중복확인
- `GET /api/auth/check-email/{email}` : 이메일 중복확인
- `POST /api/auth/refresh` : 토큰 갱신
- `GET /api/users/{id}` : 내 정보 조회
- `PUT /api/users/{id}` : 내 정보 수정
- `PUT /api/users/{id}/password` : 비밀번호 변경

### 도서
- `GET /api/books` : 도서 목록 조회(페이징)
- `GET /api/books/{id}` : 도서 상세 조회
- `GET /api/books/search?keyword=xxx` : 도서 검색
- `GET /api/books/category/{categoryId}` : 카테고리별 도서
- `GET /api/books/bestsellers` : 베스트셀러
- `GET /api/books/new` : 신간 도서
- `GET /api/books/recommended` : 추천 도서

### 장바구니
- `POST /api/cart` : 장바구니 담기
- `GET /api/cart` : 장바구니 조회
- `PUT /api/cart/{cartItemId}` : 장바구니 항목 수정
- `DELETE /api/cart/{cartItemId}` : 장바구니 항목 삭제
- `DELETE /api/cart/selected` : 선택 항목 삭제
- `DELETE /api/cart/clear` : 장바구니 비우기
- `GET /api/cart/count` : 장바구니 상품 개수

### 주문
- `POST /api/orders` : 주문 생성
- `GET /api/orders` : 내 주문 목록 조회
- `GET /api/orders/{id}` : 주문 상세 조회
- `POST /api/orders/{id}/cancel` : 주문 취소

### 카테고리
- `GET /api/categories` : 전체 카테고리
- `GET /api/categories/tree` : 카테고리 트리
- `GET /api/categories/top` : 최상위 카테고리
- `GET /api/categories/{id}` : 카테고리 상세
- `GET /api/categories/{parentId}/children` : 자식 카테고리
- `GET /api/categories/{id}/path` : 카테고리 경로

### 관리자(Admin)

#### 도서 관리
- `POST /api/admin/books` : 도서 등록
- `GET /api/admin/books` : 도서 목록/검색/정렬
- `GET /api/admin/books/{id}` : 도서 상세
- `PUT /api/admin/books/{id}` : 도서 수정
- `DELETE /api/admin/books/{id}` : 도서 삭제
- `PUT /api/admin/books/{id}/stock` : 재고 수정
- `POST /api/admin/books/{id}/stock/increase` : 재고 증가
- `POST /api/admin/books/{id}/stock/decrease` : 재고 감소
- `GET /api/admin/books/low-stock` : 재고 부족 도서
- `GET /api/admin/books/isbn/{isbn}` : ISBN으로 도서 조회

#### 카테고리 관리
- `POST /api/admin/categories` : 카테고리 등록
- `GET /api/admin/categories` : 전체 카테고리
- `GET /api/admin/categories/tree` : 카테고리 트리
- `GET /api/admin/categories/{id}` : 카테고리 상세
- `GET /api/admin/categories/level/{level}` : 레벨별 카테고리
- `GET /api/admin/categories/{parentId}/children` : 자식 카테고리
- `PUT /api/admin/categories/{id}` : 카테고리 수정
- `DELETE /api/admin/categories/{id}` : 카테고리 삭제
- `PUT /api/admin/categories/{id}/status` : 카테고리 활성/비활성

#### 주문 관리
- `GET /api/admin/orders` : 주문 목록/검색/정렬
- `GET /api/admin/orders/{id}` : 주문 상세
- `GET /api/admin/orders/order-number/{orderNumber}` : 주문번호로 조회
- `PUT /api/admin/orders/{id}/status` : 주문 상태 변경

#### 회원 관리
- `GET /api/admin/users` : 회원 목록/검색/정렬
- `GET /api/admin/users/{id}` : 회원 상세
- `GET /api/admin/users/user-id/{userId}` : 사용자ID로 회원 조회
- `GET /api/admin/users/{id}/orders` : 회원별 주문 내역
- `PUT /api/admin/users/{id}/status` : 회원 상태 변경
- `PUT /api/admin/users/{id}/grade` : 회원 등급 변경

## 📌 로깅 설정

`application.yml` 예시:

```yaml
logging.level:
  com.bookstore: DEBUG
  org.springframework.web: DEBUG
  org.hibernate.SQL: DEBUG
  org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

## 📝 개발 상태

완료된 항목 외에는 이후에 추가로 구현할 예정입니다.

### 완료된 항목
- ✅ 프로젝트 구조 및 설정
- ✅ 핵심 엔티티 및 서비스 구현
- ✅ 관리자/사용자 API 분리
- ✅ 샘플 데이터 자동 삽입

### 진행 중 / 예정
- 프론트엔드 기능 구현 (진행 전)
- 결제 API 연동 (카카오페이 등)
- 이메일 알림 기능
- 파일 업로드 기능
- 검색 최적화 (Elasticsearch 등)
- Spring Security 적용