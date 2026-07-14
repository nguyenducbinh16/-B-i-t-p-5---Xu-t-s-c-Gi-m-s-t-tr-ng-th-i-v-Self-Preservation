package com.example.customerservice.exception;

/**
 * 📌 Customer Not Found Exception
 * Ném ra khi không tìm thấy khách hàng
 */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(String message) {
        super(message);
    }

    public CustomerNotFoundException(Long id) {
        super("Khách hàng với ID " + id + " không tồn tại!");
    }
}