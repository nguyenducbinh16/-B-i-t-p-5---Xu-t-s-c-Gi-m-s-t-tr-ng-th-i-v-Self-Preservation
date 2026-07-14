package com.example.customerservice.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 📌 API Response Error - Định dạng lỗi chuẩn
 * Tất cả các response lỗi đều theo format này
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseError {

    /**
     * Thời điểm xảy ra lỗi
     */
    private LocalDateTime timestamp;

    /**
     * Mã trạng thái HTTP
     */
    private int status;

    /**
     * Loại lỗi
     */
    private String error;

    /**
     * Thông báo lỗi chi tiết
     */
    private String message;

    /**
     * Constructor với đầy đủ thông tin
     */
    public ApiResponseError(int status, String error, String message) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
    }
}