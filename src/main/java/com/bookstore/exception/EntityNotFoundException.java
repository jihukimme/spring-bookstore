package com.bookstore.exception;

public class EntityNotFoundException extends BookstoreException {
    
    public EntityNotFoundException(String entityName, Object id) {
        super(String.format("%s를 찾을 수 없습니다. ID: %s", entityName, id));
    }
    
    public EntityNotFoundException(String message) {
        super(message);
    }
}

