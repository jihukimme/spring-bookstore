package com.bookstore.exception;

public class UnauthorizedException extends BookstoreException {
    
    public UnauthorizedException(String message) {
        super(message);
    }
    
    public static UnauthorizedException forAction(String action) {
        return new UnauthorizedException(String.format("%s에 대한 권한이 없습니다.", action));
    }
}

