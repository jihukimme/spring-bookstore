package com.bookstore.exception;

public class InsufficientStockException extends BookstoreException {
    
    public InsufficientStockException(String bookTitle, int requestedQuantity, int availableStock) {
        super(String.format("재고가 부족합니다. 도서: %s, 요청 수량: %d, 재고: %d", 
                bookTitle, requestedQuantity, availableStock));
    }
    
    public InsufficientStockException(String message) {
        super(message);
    }
}

