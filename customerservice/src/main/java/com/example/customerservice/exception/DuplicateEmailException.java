package com.example.customerservice.exception;

/**
 * 📌 Duplicate Email Exception
 * Ném ra khi email đã được đăng ký
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Email " + email + " đã được đăng ký!");
    }
}