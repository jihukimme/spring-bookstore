package com.bookstore.service;

import com.bookstore.dto.BookDto;
import com.bookstore.dto.PageRequestDto;
import com.bookstore.dto.PageResponseDto;
import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import com.bookstore.exception.DuplicateEntityException;
import com.bookstore.exception.EntityNotFoundException;
import com.bookstore.exception.InsufficientStockException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public BookDto.Response createBook(BookDto.Request request) {
        log.info("도서 등록 시작: {}", request.getTitle());

        // ISBN 중복 검사
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateEntityException("도서", "ISBN", request.getIsbn());
        }

        // 카테고리 조회
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("카테고리", request.getCategoryId()));

        Book book = request.toEntity(category);
        Book savedBook = bookRepository.save(book);

        log.info("도서 등록 완료: {}", savedBook.getTitle());
        return BookDto.Response.from(savedBook);
    }

    public BookDto.Response getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("도서", id));
        return BookDto.Response.from(book);
    }

    public BookDto.Response getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new EntityNotFoundException("도서를 찾을 수 없습니다. ISBN: " + isbn));
        return BookDto.Response.from(book);
    }

    @Transactional
    public BookDto.Response updateBook(Long id, BookDto.UpdateRequest request) {
        log.info("도서 정보 수정 시작: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("도서", id));

        // 카테고리 조회
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("카테고리", request.getCategoryId()));

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setPublicationDate(request.getPublicationDate());
        book.setPrice(request.getPrice());
        book.setDiscountRate(request.getDiscountRate() != null ? request.getDiscountRate() : BigDecimal.ZERO);
        book.setDescription(request.getDescription());
        book.setImageUrl(request.getImageUrl());
        book.setPreviewUrl(request.getPreviewUrl());
        book.setPageCount(request.getPageCount());
        book.setBookSize(request.getBookSize());
        book.setWeight(request.getWeight());
        book.setStockQuantity(request.getStockQuantity());
        book.setStatus(request.getStatus() != null ? request.getStatus() : Book.BookStatus.ON_SALE);
        book.setCategory(category);

        Book updatedBook = bookRepository.save(book);
        log.info("도서 정보 수정 완료: {}", updatedBook.getTitle());

        return BookDto.Response.from(updatedBook);
    }

    @Transactional
    public void deleteBook(Long id) {
        log.info("도서 삭제 시작: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("도서", id));

        bookRepository.delete(book);
        log.info("도서 삭제 완료: {}", book.getTitle());
    }

    // 관리자용 도서 목록 조회
    public PageResponseDto<BookDto.Response> getBooks(PageRequestDto pageRequest, BookDto.SearchRequest searchRequest) {
        log.info("도서 목록 조회: page={}, size={}", pageRequest.getPage(), pageRequest.getSize());

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if (pageRequest.getSortBy() != null) {
            Sort.Direction direction = "desc".equalsIgnoreCase(pageRequest.getSortDirection()) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
            sort = Sort.by(direction, pageRequest.getSortBy());
        }

        Page<Book> bookPage = bookRepository.findBooksWithFilters(
                searchRequest != null ? searchRequest.getTitle() : null,
                searchRequest != null ? searchRequest.getPublisher() : null,
                searchRequest != null ? searchRequest.getAuthor() : null,
                searchRequest != null ? searchRequest.getStatus() : null,
                searchRequest != null ? searchRequest.getMinStock() : null,
                searchRequest != null ? searchRequest.getStartDate() : null,
                searchRequest != null ? searchRequest.getEndDate() : null,
                pageRequest.getPageable(sort)
        );

        Page<BookDto.Response> responsePage = bookPage.map(BookDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    // 사용자용 도서 검색
    public PageResponseDto<BookDto.Response> searchBooks(String keyword, PageRequestDto pageRequest) {
        log.info("도서 검색: keyword={}", keyword);

        Sort sort = Sort.by(Sort.Direction.DESC, "salesCount", "rating");
        Page<Book> bookPage = bookRepository.searchBooks(keyword, pageRequest.getPageable(sort));

        Page<BookDto.Response> responsePage = bookPage.map(BookDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    // 카테고리별 도서 조회
    public PageResponseDto<BookDto.Response> getBooksByCategory(Long categoryId, PageRequestDto pageRequest) {
        log.info("카테고리별 도서 조회: categoryId={}", categoryId);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("카테고리", categoryId));

        Sort sort = Sort.by(Sort.Direction.DESC, "salesCount");
        Page<Book> bookPage = bookRepository.findByCategory(category, pageRequest.getPageable(sort));

        Page<BookDto.Response> responsePage = bookPage.map(BookDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    // 베스트셀러 조회
    public PageResponseDto<BookDto.Response> getBestSellers(PageRequestDto pageRequest) {
        log.info("베스트셀러 조회");

        Page<Book> bookPage = bookRepository.findBestSellers(pageRequest.getPageable());
        Page<BookDto.Response> responsePage = bookPage.map(BookDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    // 신간 도서 조회
    public PageResponseDto<BookDto.Response> getNewBooks(PageRequestDto pageRequest) {
        log.info("신간 도서 조회");

        Page<Book> bookPage = bookRepository.findNewBooks(pageRequest.getPageable());
        Page<BookDto.Response> responsePage = bookPage.map(BookDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    // 추천 도서 조회
    public PageResponseDto<BookDto.Response> getRecommendedBooks(PageRequestDto pageRequest) {
        log.info("추천 도서 조회");

        Page<Book> bookPage = bookRepository.findRecommendedBooks(pageRequest.getPageable());
        Page<BookDto.Response> responsePage = bookPage.map(BookDto.Response::from);
        return new PageResponseDto<>(responsePage);
    }

    // 재고 관리
    @Transactional
    public void updateStock(Long id, int quantity) {
        log.info("재고 수정: id={}, quantity={}", id, quantity);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("도서", id));

        book.setStockQuantity(quantity);
        if (quantity > 0 && book.getStatus() == Book.BookStatus.TEMPORARILY_OUT_OF_STOCK) {
            book.setStatus(Book.BookStatus.ON_SALE);
        } else if (quantity == 0) {
            book.setStatus(Book.BookStatus.TEMPORARILY_OUT_OF_STOCK);
        }

        bookRepository.save(book);
    }

    @Transactional
    public void decreaseStock(Long id, int quantity) {
        log.info("재고 감소: id={}, quantity={}", id, quantity);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("도서", id));

        if (book.getStockQuantity() < quantity) {
            throw new InsufficientStockException(book.getTitle(), quantity, book.getStockQuantity());
        }

        book.decreaseStock(quantity);
        bookRepository.save(book);
    }

    @Transactional
    public void increaseStock(Long id, int quantity) {
        log.info("재고 증가: id={}, quantity={}", id, quantity);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("도서", id));

        book.increaseStock(quantity);
        bookRepository.save(book);
    }

    // 재고 부족 도서 조회
    public List<BookDto.Response> getLowStockBooks(int threshold) {
        log.info("재고 부족 도서 조회: threshold={}", threshold);

        List<Book> books = bookRepository.findLowStockBooks(threshold);
        return books.stream()
                .map(BookDto.Response::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateBookRating(Long bookId, BigDecimal newRating, int reviewCount) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("도서", bookId));
        
        book.setRating(newRating);
        book.setReviewCount(reviewCount);
        bookRepository.save(book);
    }

    @Transactional
    public void increaseSalesCount(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("도서", bookId));
        
        book.setSalesCount(book.getSalesCount() + quantity);
        // 판매지수 계산 (간단한 공식: 판매량 * 평점)
        BigDecimal salesIndex = BigDecimal.valueOf(book.getSalesCount())
                .multiply(book.getRating() != null ? book.getRating() : BigDecimal.ONE);
        book.setSalesIndex(salesIndex);
        
        bookRepository.save(book);
    }

    // HomeViewController에서 사용하는 메서드들
    public List<BookDto.Response> getBestsellers(int limit) {
        log.info("베스트셀러 조회: limit={}", limit);
        PageRequestDto pageRequest = PageRequestDto.builder()
                .page(1)
                .size(limit)
                .build();
        
        Page<Book> bookPage = bookRepository.findBestSellers(pageRequest.getPageable());
        return bookPage.getContent().stream()
                .map(BookDto.Response::from)
                .collect(Collectors.toList());
    }

    public List<BookDto.Response> getNewBooks(int limit) {
        log.info("신간 도서 조회: limit={}", limit);
        PageRequestDto pageRequest = PageRequestDto.builder()
                .page(1)
                .size(limit)
                .build();
        
        Page<Book> bookPage = bookRepository.findNewBooks(pageRequest.getPageable());
        return bookPage.getContent().stream()
                .map(BookDto.Response::from)
                .collect(Collectors.toList());
    }

    // AdminViewController에서 사용하는 메서드
    public Long getTotalBookCount() {
        return bookRepository.count();
    }
}

