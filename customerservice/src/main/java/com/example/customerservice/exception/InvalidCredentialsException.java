package com.example.customerservice.exception;

/**
 * 📌 Invalid Credentials Exception
 * Ném ra khi email hoặc password không đúng
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Email hoặc mật khẩu không đúng!");
    }

    public InvalidCredentialsException(String message) {
        super(message);
    }
}