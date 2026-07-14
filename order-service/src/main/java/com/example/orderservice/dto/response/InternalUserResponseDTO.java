package com.example.userservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 📌 Internal User Response DTO
 * Dành riêng cho các service nội bộ gọi nhau
 * Chỉ chứa thông tin cần thiết cho Notification-Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternalUserResponseDTO {

    private Long id;
    private String fullName;
    private String username;
    private String email;        // ⭐ Quan trọng: Email để gửi notification
    private String phoneNumber;
    private Boolean isActive;
}