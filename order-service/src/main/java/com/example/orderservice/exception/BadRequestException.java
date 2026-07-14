package com.example.orderservice.exception;

/**
 * 📌 Custom Exception - Xử lý lỗi Request không hợp lệ
 * Sẽ trả về HTTP 400 Bad Request
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}