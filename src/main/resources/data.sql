-- 카테고리 데이터
INSERT INTO categories (id, name, description, level, parent_id, sort_order, is_active, created_at, updated_at)
VALUES (1, '소설', '다양한 장르의 소설', 1, NULL, 1, true, NOW(), NOW()),
       (2, '에세이', '감성적인 에세이 모음', 1, NULL, 2, true, NOW(), NOW()),
       (3, '자기계발', '성장과 발전을 위한 도서', 1, NULL, 3, true, NOW(), NOW()),
       (4, '경영/경제', '비즈니스와 경제 관련 도서', 1, NULL, 4, true, NOW(), NOW()),
       (5, '과학/기술', '과학과 기술 분야 도서', 1, NULL, 5, true, NOW(), NOW()),
       (6, '한국소설', '한국 작가의 소설', 2, 1, 1, true, NOW(), NOW()),
       (7, '외국소설', '해외 작가의 소설', 2, 1, 2, true, NOW(), NOW()),
       (8, '추리/스릴러', '추리와 스릴러 소설', 2, 1, 3, true, NOW(), NOW());

-- 사용자 데이터 (비밀번호는 'password123'을 BCrypt로 암호화한 값)
INSERT INTO users (id, user_id, password, name, email, phone, address, last_login_at, status, role, grade, created_at,
                   updated_at)
VALUES (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9tYjKUznmkQr6Lm', '관리자', 'admin@bookstore.com',
        '010-1234-5678', '서울시 강남구', NOW(), 'ACTIVE', 'ADMIN', 'PLATINUM', NOW(), NOW()),
       (2, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9tYjKUznmkQr6Lm', '김독서', 'user1@example.com',
        '010-2345-6789', '서울시 서초구', NOW(), 'ACTIVE', 'USER', 'GOLD', NOW(), NOW()),
       (3, 'user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9tYjKUznmkQr6Lm', '이책읽', 'user2@example.com',
        '010-3456-7890', '서울시 송파구', NOW(), 'ACTIVE', 'USER', 'SILVER', NOW(), NOW()),
       (4, 'user3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9tYjKUznmkQr6Lm', '박문학', 'user3@example.com',
        '010-4567-8901', '경기도 성남시', NOW(), 'ACTIVE', 'USER', 'BRONZE', NOW(), NOW());

-- 도서 데이터
INSERT INTO books (id, isbn, title, author, publisher, publication_date, price, discount_rate, description, image_url,
                   preview_url, page_count, book_size, weight, stock_quantity, status, rating, review_count,
                   sales_count, sales_index, category_id, created_at, updated_at)
VALUES (1, '9788936433598', '82년생 김지영', '조남주', '민음사', '2016-10-14', 13800.00, 10.00, '2016년 한국 문학계를 뜨겁게 달군 화제작.',
        'https://covers.openlibrary.org/b/id/10523385-L.jpg', NULL, 216, '128*188mm', 280, 50, 'ON_SALE', 4.2, 1250,
        3500, 14700.00, 6, NOW(), NOW()),
       (2, '9788954655927', '미움받을 용기', '기시미 이치로, 고가 후미타케', '인플루엔셜', '2014-11-17', 14900.00, 15.00, '아들러 심리학 기반 자기계발서.',
        'https://covers.openlibrary.org/b/id/11153481-L.jpg', NULL, 336, '140*210mm', 450, 75, 'ON_SALE', 4.5, 2100,
        5200, 23400.00, 3, NOW(), NOW()),
       (3, '9788937460777', '데미안', '헤르만 헤세', '민음사', '2019-03-15', 11000.00, 5.00, '자아를 찾아가는 소년의 이야기.',
        'https://covers.openlibrary.org/b/id/10958308-L.jpg', NULL, 248, '128*188mm', 320, 30, 'ON_SALE', 4.3, 850,
        1200, 5160.00, 7, NOW(), NOW()),
       (4, '9788932917245', '아몬드', '손원평', '창비', '2017-03-31', 12600.00, 8.00, '감정을 느끼지 못하는 소년의 성장 이야기.',
        'https://covers.openlibrary.org/b/id/10488814-L.jpg', NULL, 267, '140*210mm', 380, 40, 'ON_SALE', 4.4, 920,
        1800, 7920.00, 6, NOW(), NOW()),
       (5, '9788954642583', '사피엔스', '유발 하라리', '김영사', '2015-11-02', 22500.00, 12.00, '인류의 역사를 조망한 베스트셀러.',
        'https://covers.openlibrary.org/b/id/10420338-L.jpg', NULL, 636, '152*225mm', 780, 60, 'ON_SALE', 4.6, 3200,
        4500, 20700.00, 5, NOW(), NOW()),
       (6, '9788936434267', '완득이', '김려령', '창비', '2008-05-30', 11000.00, 0.00, '청소년 성장소설.',
        'https://covers.openlibrary.org/b/id/10521447-L.jpg', NULL, 284, '140*210mm', 350, 25, 'ON_SALE', 4.1, 650, 900,
        3690.00, 6, NOW(), NOW()),
       (7, '9788954429184', '언어의 온도', '이기주', '말글터', '2016-08-22', 14000.00, 7.00, '따뜻한 글과 말에 대한 에세이.',
        'https://covers.openlibrary.org/b/id/10393599-L.jpg', NULL, 272, '140*200mm', 320, 45, 'ON_SALE', 4.0, 1100,
        2200, 8800.00, 2, NOW(), NOW()),
       (8, '9788937462788', '1984', '조지 오웰', '민음사', '2020-07-10', 13500.00, 10.00, '디스토피아 소설의 고전.',
        'https://covers.openlibrary.org/b/id/10479488-L.jpg', NULL, 424, '128*188mm', 480, 35, 'ON_SALE', 4.7, 1800,
        2800, 13160.00, 7, NOW(), NOW()),
       (9, '9788954655934', '부의 추월차선', '엠제이 드마코', '토네이도', '2013-06-24', 16800.00, 20.00, '기존 공식을 뒤엎는 부자 되기 전략.',
        'https://covers.openlibrary.org/b/id/11061895-L.jpg', NULL, 456, '152*225mm', 650, 55, 'ON_SALE', 4.3, 1500,
        2100, 9030.00, 4, NOW(), NOW()),
       (10, '9788936433574', '채식주의자', '한강', '창비', '2007-10-30', 12000.00, 5.00, '2016 맨부커상 수상작.',
        'https://covers.openlibrary.org/b/id/10839568-L.jpg', NULL, 158, '140*210mm', 250, 20, 'ON_SALE', 4.1, 980,
        1500, 6150.00, 6, NOW(), NOW());

-- 주문 데이터 (데이터 정합성 수정)
INSERT INTO orders (id, order_number, user_id, order_date, status, total_amount, discount_amount, final_amount,
                    shipping_address, shipping_phone, recipient_name, payment_method, payment_status, memo, created_at,
                    updated_at)
VALUES (1, 'ORD202412010001', 2, '2024-12-01 10:30:00', 'DELIVERED', 27600.00, 2760.00, 24840.00, '서울시 서초구 서초대로 123',
        '010-2345-6789', '김독서', '카드결제', 'COMPLETED', '빠른 배송 부탁드립니다.', '2024-12-01 10:30:00', '2024-12-03 14:20:00'),
       -- [수정됨] 주문 2: order_items에 맞게 금액(total, discount, final)을 재계산하여 수정
       (2, 'ORD202412020002', 3, '2024-12-02 15:45:00', 'SHIPPED', 14900.00, 2235.00, 12665.00, '서울시 송파구 올림픽로 456',
        '010-3456-7890', '이책읽', '무통장입금', 'COMPLETED', '', '2024-12-02 15:45:00', '2024-12-03 09:15:00'),
       -- [수정됨] 주문 3: order_items에 맞게 금액(total, discount, final)을 재계산하여 수정
       (3, 'ORD202412030003', 4, '2024-12-03 09:20:00', 'PREPARING', 22500.00, 2700.00, 19800.00, '경기도 성남시 분당구 정자로 789',
        '010-4567-8901', '박문학', '카드결제', 'COMPLETED', '주말 배송 가능한가요?', '2024-12-03 09:20:00', '2024-12-03 09:20:00');

-- 주문 아이템 데이터
INSERT INTO order_items (id, order_id, book_id, quantity, unit_price, total_price, created_at, updated_at)
VALUES (1, 1, 1, 2, 12420.00, 24840.00, '2024-12-01 10:30:00', '2024-12-01 10:30:00'),
       (2, 2, 2, 1, 12665.00, 12665.00, '2024-12-02 15:45:00', '2024-12-02 15:45:00'),
       (3, 3, 5, 1, 19800.00, 19800.00, '2024-12-03 09:20:00', '2024-12-03 09:20:00');

-- 장바구니 데이터
INSERT INTO carts (id, user_id, created_at, updated_at)
VALUES (1, 2, NOW(), NOW()),
       (2, 3, NOW(), NOW()),
       (3, 4, NOW(), NOW());

-- 장바구니 상품 데이터
INSERT INTO cart_items (id, cart_id, book_id, quantity, created_at, updated_at)
VALUES (1, 1, 3, 1, NOW(), NOW()),
       (2, 1, 4, 2, NOW(), NOW()),
       (3, 2, 6, 1, NOW(), NOW()),
       (4, 3, 7, 1, NOW(), NOW()),
       (5, 3, 8, 1, NOW(), NOW());

-- 리뷰 데이터
INSERT INTO reviews (id, user_id, book_id, rating, title, content, is_recommended, helpful_count, created_at,
                     updated_at)
VALUES (1, 2, 1, 5, '정말 좋은 책입니다', '현실적이고 공감되는 내용이었습니다. 많은 생각을 하게 만드는 책이네요.', true, 15, '2024-11-15 14:30:00',
        '2024-11-15 14:30:00'),
       (2, 3, 2, 4, '도움이 되었어요', '자기계발에 관심이 있다면 꼭 읽어보세요. 실용적인 조언들이 많습니다.', true, 8, '2024-11-20 16:45:00',
        '2024-11-20 16:45:00'),
       (3, 4, 3, 5, '고전의 힘', '시간이 지나도 변하지 않는 가치를 담고 있는 책입니다.', true, 12, '2024-11-25 11:20:00', '2024-11-25 11:20:00'),
       (4, 2, 4, 4, '감동적인 이야기', '청소년뿐만 아니라 어른이 읽어도 좋은 책입니다.', true, 6, '2024-11-28 19:10:00', '2024-11-28 19:10:00'),
       (5, 3, 5, 5, '인류사의 새로운 관점', '역사를 바라보는 새로운 시각을 제공해주는 훌륭한 책입니다.', true, 20, '2024-12-01 13:25:00',
        '2024-12-01 13:25:00');