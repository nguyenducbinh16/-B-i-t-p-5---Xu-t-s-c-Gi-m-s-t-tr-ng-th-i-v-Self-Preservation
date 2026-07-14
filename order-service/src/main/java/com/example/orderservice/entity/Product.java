package com.example.orderservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(unique = true, nullable = false, length = 50)
    private String sku;

    @Column(name = "import_price", nullable = false)
    private Double importPrice; // ⚠️ THÔNG TIN NHẠY CẢM

    @Column(name = "sell_price", nullable = false)
    private Double sellPrice;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity; // ⚠️ THÔNG TIN NHẠY CẢM

    @Column(length = 500)
    private String description;

    private String supplier; // ⚠️ THÔNG TIN NHẠY CẢM

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}