package com.example.orderservice.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 📌 Order Request DTO - Dữ liệu gửi từ Client lên Server
 * Chỉ chứa thông tin cần thiết để tạo đơn hàng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDTO {

    /**
     * ID của học viên (Student)
     */
    @NotNull(message = "Student ID is required")
    @Positive(message = "Student ID must be positive")
    private Long studentId;

    /**
     * ID của khóa học (Course)
     */
    @NotNull(message = "Course ID is required")
    @Positive(message = "Course ID must be positive")
    private Long courseId;
}