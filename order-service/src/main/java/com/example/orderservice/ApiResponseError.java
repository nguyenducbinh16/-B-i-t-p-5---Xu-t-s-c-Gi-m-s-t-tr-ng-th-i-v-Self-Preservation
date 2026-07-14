package com.example.orderservice.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 📌 API Response Error - Định dạng lỗi chuẩn cho toàn hệ thống
 * Tất cả các response lỗi đều phải có format này
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseError {

    /**
     * Thời điểm xảy ra lỗi (ISO 8601 format)
     * Ví dụ: 2024-03-20T10:00:00
     */
    private LocalDateTime timestamp;

    /**
     * Mã trạng thái HTTP
     * Ví dụ: 404, 400, 500, ...
     */
    private int status;

    /**
     * Loại lỗi (Error Type)
     * Ví dụ: NOT_FOUND, BAD_REQUEST, INTERNAL_SERVER_ERROR, ...
     */
    private String error;

    /**
     * Thông báo lỗi chi tiết cho người dùng
     * Ví dụ: "Order với ID 999 không tồn tại trên hệ thống!"
     */
    private String message;

    /**
     * Đường dẫn API bị lỗi
     * Ví dụ: "/api/v1/orders/999"
     */
    private String path;

    /**
     * Constructor đầy đủ (tự động tạo timestamp)
     */
    public ApiResponseError(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    /**
     * Constructor không có path (cho các lỗi validation)
     */
    public ApiResponseError(int status, String error, String message) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = null;
    }
}