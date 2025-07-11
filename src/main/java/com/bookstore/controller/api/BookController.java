package com.bookstore.controller.api;

import com.bookstore.dto.BookDto;
import com.bookstore.dto.PageRequestDto;
import com.bookstore.dto.PageResponseDto;
import com.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<PageResponseDto<BookDto.Response>> getBooks(
            @ModelAttribute PageRequestDto pageRequest) {
        log.info("도서 목록 조회 요청: page={}, size={}", pageRequest.getPage(), pageRequest.getSize());
        PageResponseDto<BookDto.Response> response = bookService.getBooks(pageRequest, null);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDto.Response> getBook(@PathVariable Long id) {
        log.info("도서 상세 조회 요청: id={}", id);
        BookDto.Response response = bookService.getBookById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponseDto<BookDto.Response>> searchBooks(
            @RequestParam String keyword,
            @ModelAttribute PageRequestDto pageRequest) {
        log.info("도서 검색 요청: keyword={}", keyword);
        PageResponseDto<BookDto.Response> response = bookService.searchBooks(keyword, pageRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<PageResponseDto<BookDto.Response>> getBooksByCategory(
            @PathVariable Long categoryId,
            @ModelAttribute PageRequestDto pageRequest) {
        log.info("카테고리별 도서 조회 요청: categoryId={}", categoryId);
        PageResponseDto<BookDto.Response> response = bookService.getBooksByCategory(categoryId, pageRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/bestsellers")
    public ResponseEntity<PageResponseDto<BookDto.Response>> getBestSellers(
            @ModelAttribute PageRequestDto pageRequest) {
        log.info("베스트셀러 조회 요청");
        PageResponseDto<BookDto.Response> response = bookService.getBestSellers(pageRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/new")
    public ResponseEntity<PageResponseDto<BookDto.Response>> getNewBooks(
            @ModelAttribute PageRequestDto pageRequest) {
        log.info("신간 도서 조회 요청");
        PageResponseDto<BookDto.Response> response = bookService.getNewBooks(pageRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recommended")
    public ResponseEntity<PageResponseDto<BookDto.Response>> getRecommendedBooks(
            @ModelAttribute PageRequestDto pageRequest) {
        log.info("추천 도서 조회 요청");
        PageResponseDto<BookDto.Response> response = bookService.getRecommendedBooks(pageRequest);
        return ResponseEntity.ok(response);
    }
}

