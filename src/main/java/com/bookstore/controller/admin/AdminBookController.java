package com.bookstore.controller.admin;

import com.bookstore.dto.BookDto;
import com.bookstore.dto.PageRequestDto;
import com.bookstore.dto.PageResponseDto;
import com.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/admin/books")
@RequiredArgsConstructor
public class AdminBookController {

    private final BookService bookService;

    @PostMapping
    public ResponseEntity<BookDto.Response> createBook(@Valid @RequestBody BookDto.Request request) {
        log.info("도서 등록 요청: {}", request.getTitle());
        BookDto.Response response = bookService.createBook(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PageResponseDto<BookDto.Response>> getBooks(
            @ModelAttribute PageRequestDto pageRequest,
            @ModelAttribute BookDto.SearchRequest searchRequest) {
        log.info("도서 목록 조회 요청: page={}, size={}", pageRequest.getPage(), pageRequest.getSize());
        PageResponseDto<BookDto.Response> response = bookService.getBooks(pageRequest, searchRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDto.Response> getBook(@PathVariable Long id) {
        log.info("도서 상세 조회 요청: id={}", id);
        BookDto.Response response = bookService.getBookById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDto.Response> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookDto.UpdateRequest request) {
        log.info("도서 수정 요청: id={}", id);
        BookDto.Response response = bookService.updateBook(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        log.info("도서 삭제 요청: id={}", id);
        bookService.deleteBook(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<Void> updateStock(
            @PathVariable Long id,
            @RequestParam int quantity) {
        log.info("재고 수정 요청: id={}, quantity={}", id, quantity);
        bookService.updateStock(id, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/stock/increase")
    public ResponseEntity<Void> increaseStock(
            @PathVariable Long id,
            @RequestParam int quantity) {
        log.info("재고 증가 요청: id={}, quantity={}", id, quantity);
        bookService.increaseStock(id, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/stock/decrease")
    public ResponseEntity<Void> decreaseStock(
            @PathVariable Long id,
            @RequestParam int quantity) {
        log.info("재고 감소 요청: id={}, quantity={}", id, quantity);
        bookService.decreaseStock(id, quantity);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<BookDto.Response>> getLowStockBooks(
            @RequestParam(defaultValue = "10") int threshold) {
        log.info("재고 부족 도서 조회 요청: threshold={}", threshold);
        List<BookDto.Response> response = bookService.getLowStockBooks(threshold);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookDto.Response> getBookByIsbn(@PathVariable String isbn) {
        log.info("ISBN으로 도서 조회 요청: isbn={}", isbn);
        BookDto.Response response = bookService.getBookByIsbn(isbn);
        return ResponseEntity.ok(response);
    }
}

