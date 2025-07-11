package com.bookstore.controller.view;

import com.bookstore.annotation.PublicAccess;
import com.bookstore.service.BookService;
import com.bookstore.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Slf4j
@Controller
@RequiredArgsConstructor
public class HomeViewController {

    private final BookService bookService;
    private final CategoryService categoryService;

    @PublicAccess
    @GetMapping("/")
    public String home(Model model) {
        log.info("메인 페이지 요청");
        
        try {
            // 베스트셀러 도서 목록 (판매량 기준 상위 10개)
            model.addAttribute("bestsellers", bookService.getBestsellers(10));
            
            // 신간 도서 목록 (최근 등록된 10개)
            model.addAttribute("newBooks", bookService.getNewBooks(10));
            
            // 카테고리 목록
            model.addAttribute("categories", categoryService.getAllCategories());
            
            // 인기 검색어 (추후 구현)
            // model.addAttribute("popularKeywords", searchService.getPopularKeywords(10));
            
        } catch (Exception e) {
            log.error("메인 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
        }
        
        return "index";
    }

    @PublicAccess
    @GetMapping("/books")
    public String bookList(Model model) {
        log.info("도서 목록 페이지 요청");
        
        try {
            // 카테고리 목록
            model.addAttribute("categories", categoryService.getAllCategories());
            
        } catch (Exception e) {
            log.error("도서 목록 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
        }
        
        return "books/list";
    }

    @PublicAccess
    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        log.info("도서 상세 페이지 요청: {}", id);
        
        try {
            // 도서 상세 정보
            model.addAttribute("book", bookService.getBookById(id));
            
            // 관련 도서 (같은 카테고리의 다른 도서들)
            // model.addAttribute("relatedBooks", bookService.getRelatedBooks(id, 5));
            
            // 리뷰 목록 (추후 구현)
            // model.addAttribute("reviews", reviewService.getReviewsByBookId(id));
            
        } catch (Exception e) {
            log.error("도서 상세 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
            return "error/404";
        }
        
        return "books/detail";
    }

    @PublicAccess
    @GetMapping("/login")
    public String login() {
        log.info("로그인 페이지 요청");
        return "auth/login";
    }

    @PublicAccess
    @GetMapping("/register")
    public String register() {
        log.info("회원가입 페이지 요청");
        return "auth/register";
    }

    // 인증이 필요한 페이지들
    @GetMapping("/cart")
    public String cart() {
        log.info("장바구니 페이지 요청");
        return "cart/index";
    }

    @GetMapping("/orders")
    public String orders() {
        log.info("주문 목록 페이지 요청");
        return "orders/list";
    }

    @GetMapping("/mypage")
    public String mypage() {
        log.info("마이페이지 요청");
        return "user/mypage";
    }

    // 에러 페이지들 (공개)
    @PublicAccess
    @GetMapping("/error/403")
    public String error403() {
        log.info("403 에러 페이지 요청");
        return "error/403";
    }

    @PublicAccess
    @GetMapping("/error/404")
    public String error404() {
        log.info("404 에러 페이지 요청");
        return "error/404";
    }

    @PublicAccess
    @GetMapping("/error/500")
    public String error500() {
        log.info("500 에러 페이지 요청");
        return "error/500";
    }
}

