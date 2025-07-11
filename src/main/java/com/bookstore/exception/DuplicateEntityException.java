package com.bookstore.exception;

public class DuplicateEntityException extends BookstoreException {
    
    public DuplicateEntityException(String entityName, String field, Object value) {
        super(String.format("이미 존재하는 %s입니다. %s: %s", entityName, field, value));
    }
    
    public DuplicateEntityException(String message) {
        super(message);
    }
}

