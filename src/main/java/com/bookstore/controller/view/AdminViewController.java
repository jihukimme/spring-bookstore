package com.bookstore.controller.view;

import com.bookstore.annotation.AdminOnly;
import com.bookstore.service.BookService;
import com.bookstore.service.CategoryService;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@AdminOnly
public class AdminViewController {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping("")
    public String dashboard(Model model) {
        log.info("관리자 대시보드 요청");
        
        try {
            // 대시보드 통계 정보
            model.addAttribute("totalBooks", bookService.getTotalBookCount());
            model.addAttribute("totalOrders", orderService.getTotalOrderCount());
            model.addAttribute("totalUsers", userService.getTotalUserCount());
            
            // 최근 주문 목록
            model.addAttribute("recentOrders", orderService.getRecentOrders(10));
            
            // 재고 부족 도서
            model.addAttribute("lowStockBooks", bookService.getLowStockBooks(10));
            
        } catch (Exception e) {
            log.error("관리자 대시보드 데이터 로딩 중 오류 발생: {}", e.getMessage());
        }
        
        return "admin/dashboard";
    }

    @GetMapping("/books")
    public String bookManagement(Model model) {
        log.info("도서 관리 페이지 요청");
        
        try {
            // 카테고리 목록 (도서 등록/수정 시 필요)
            model.addAttribute("categories", categoryService.getAllCategories());
            
        } catch (Exception e) {
            log.error("도서 관리 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
        }
        
        return "admin/books/list";
    }

    @GetMapping("/books/new")
    public String bookRegistration(Model model) {
        log.info("도서 등록 페이지 요청");
        
        try {
            // 카테고리 목록
            model.addAttribute("categories", categoryService.getAllCategories());
            
        } catch (Exception e) {
            log.error("도서 등록 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
        }
        
        return "admin/books/form";
    }

    @GetMapping("/books/{id}/edit")
    public String bookEdit(@PathVariable Long id, Model model) {
        log.info("도서 수정 페이지 요청: {}", id);
        
        try {
            // 도서 정보
            model.addAttribute("book", bookService.getBookById(id));
            
            // 카테고리 목록
            model.addAttribute("categories", categoryService.getAllCategories());
            
        } catch (Exception e) {
            log.error("도서 수정 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
            return "error/404";
        }
        
        return "admin/books/form";
    }

    @GetMapping("/orders")
    public String orderManagement() {
        log.info("주문 관리 페이지 요청");
        return "admin/orders/list";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        log.info("주문 상세 페이지 요청: {}", id);
        
        try {
            // 주문 상세 정보
            model.addAttribute("order", orderService.getOrderById(id));
            
        } catch (Exception e) {
            log.error("주문 상세 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
            return "error/404";
        }
        
        return "admin/orders/detail";
    }

    @GetMapping("/users")
    public String userManagement() {
        log.info("회원 관리 페이지 요청");
        return "admin/users/list";
    }

    @GetMapping("/users/{id}")
    public String userDetail(@PathVariable Long id, Model model) {
        log.info("회원 상세 페이지 요청: {}", id);
        
        try {
            // 회원 상세 정보
            model.addAttribute("user", userService.getUserById(id));
            
            // 회원의 주문 내역
            model.addAttribute("userOrders", orderService.getOrdersByUserId(id));
            
        } catch (Exception e) {
            log.error("회원 상세 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
            return "error/404";
        }
        
        return "admin/users/detail";
    }

    @GetMapping("/categories")
    public String categoryManagement(Model model) {
        log.info("카테고리 관리 페이지 요청");
        
        try {
            // 카테고리 목록
            model.addAttribute("categories", categoryService.getAllCategories());
            
        } catch (Exception e) {
            log.error("카테고리 관리 페이지 데이터 로딩 중 오류 발생: {}", e.getMessage());
        }
        
        return "admin/categories/list";
    }
}

