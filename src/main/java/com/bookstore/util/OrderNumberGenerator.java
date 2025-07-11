package com.bookstore.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class OrderNumberGenerator {
    
    private static final AtomicLong counter = new AtomicLong(1);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    
    public String generateOrderNumber() {
        String dateStr = LocalDateTime.now().format(DATE_FORMAT);
        long sequence = counter.getAndIncrement();
        return String.format("ORD%s%06d", dateStr, sequence % 1000000);
    }
}

