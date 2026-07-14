package com.example.orderservice.exception;

import lombok.Getter;

/**
 * 📌 Custom Exception - Xử lý lỗi khi tài nguyên không tồn tại
 * Sẽ được GlobalExceptionHandler bắt và trả về HTTP 404 Not Found
 */
@Getter
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Tên của resource (ví dụ: Order, Product, User, ...)
     */
    private final String resourceName;

    /**
     * Tên trường được tìm kiếm (ví dụ: id, email, username, ...)
     */
    private final String fieldName;

    /**
     * Giá trị của trường được tìm kiếm (ví dụ: 999, "john@email.com", ...)
     */
    private final Object fieldValue;

    /**
     * Constructor 1: Đầy đủ thông tin
     * Ví dụ: new ResourceNotFoundException("Order", "ID", 999)
     * => Message: "Order không tồn tại với ID: '999'"
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s không tồn tại với %s: '%s'",
                resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Constructor 2: Chỉ với message
     * Ví dụ: new ResourceNotFoundException("Không tìm thấy dữ liệu")
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
    }
}