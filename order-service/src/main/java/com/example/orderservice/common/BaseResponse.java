package com.example.orderservice.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 📌 Base Response - Định dạng response chuẩn cho toàn hệ thống
 * Tất cả các API đều trả về định dạng này
 *
 * @param <T> Kiểu dữ liệu của data (OrderResponseDTO, ProductResponseDTO, ...)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BaseResponse<T> {

    /**
     * Trạng thái của request (true = thành công, false = thất bại)
     */
    private boolean success;

    /**
     * Mã trạng thái HTTP
     * Ví dụ: 200, 201, 400, 404, 500
     */
    private int status;

    /**
     * Thông báo cho người dùng
     * Ví dụ: "Tạo đơn hàng thành công!", "Không tìm thấy khóa học"
     */
    private String message;

    /**
     * Dữ liệu trả về (có thể null nếu có lỗi)
     */
    private T data;

    /**
     * Thời gian response (timestamp)
     */
    private String timestamp;

    /**
     * Tạo response thành công (có data)
     */
    public static <T> BaseResponse<T> success(T data, String message) {
        return BaseResponse.<T>builder()
                .success(true)
                .status(200)
                .message(message)
                .data(data)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }

    /**
     * Tạo response thành công (không data)
     */
    public static <T> BaseResponse<T> success(String message) {
        return BaseResponse.<T>builder()
                .success(true)
                .status(200)
                .message(message)
                .data(null)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }

    /**
     * Tạo response thành công với status code tùy chỉnh (ví dụ: 201 Created)
     */
    public static <T> BaseResponse<T> success(T data, String message, int status) {
        return BaseResponse.<T>builder()
                .success(true)
                .status(status)
                .message(message)
                .data(data)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }

    /**
     * Tạo response thất bại
     */
    public static <T> BaseResponse<T> error(String message, int status) {
        return BaseResponse.<T>builder()
                .success(false)
                .status(status)
                .message(message)
                .data(null)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }

    /**
     * Tạo response thất bại với dữ liệu kèm theo
     */
    public static <T> BaseResponse<T> error(T data, String message, int status) {
        return BaseResponse.<T>builder()
                .success(false)
                .status(status)
                .message(message)
                .data(data)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }
}