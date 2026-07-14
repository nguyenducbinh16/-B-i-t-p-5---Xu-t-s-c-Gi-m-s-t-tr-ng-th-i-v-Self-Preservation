package com.example.orderservice.exception;

/**
 * 📌 Custom Exception cho Order - Kế thừa từ ResourceNotFoundException
 * Chuyên dụng cho các lỗi liên quan đến Order
 */
public class OrderNotFoundException extends ResourceNotFoundException {

    /**
     * Constructor 1: Tìm kiếm Order theo ID
     * Ví dụ: new OrderNotFoundException(999L)
     * => Message: "Order không tồn tại với ID: '999'"
     */
    public OrderNotFoundException(Long id) {
        super("Order", "ID", id);
    }

    /**
     * Constructor 2: Tìm kiếm Order theo các trường khác
     * Ví dụ: new OrderNotFoundException("orderNumber", "ORD-001")
     */
    public OrderNotFoundException(String fieldName, Object fieldValue) {
        super("Order", fieldName, fieldValue);
    }

    /**
     * Constructor 3: Chỉ với message
     */
    public OrderNotFoundException(String message) {
        super(message);
    }
}