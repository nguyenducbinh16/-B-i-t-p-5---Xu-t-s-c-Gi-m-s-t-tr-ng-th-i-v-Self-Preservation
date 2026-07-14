package com.example.orderservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDetailDTO {
    private Long id;
    private String name;
    private String sku;
    private Double importPrice;    // ✅ Chỉ admin mới thấy
    private Double sellPrice;
    private Integer stockQuantity; // ✅ Chỉ admin mới thấy
    private String description;
    private String supplier;       // ✅ Chỉ admin mới thấy
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isActive;
}