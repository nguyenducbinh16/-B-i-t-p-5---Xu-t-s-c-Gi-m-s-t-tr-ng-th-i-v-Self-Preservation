package com.example.orderservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 📌 Order Response DTO - Dữ liệu trả về cho Client
 * Chỉ chứa thông tin cần thiết, không lộ thông tin nhạy cảm
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponseDTO {

    private Long id;
    private String orderNumber;
    private Long studentId;
    private Long courseId;
    private String courseName;
    private Double coursePrice;
    private Double totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}