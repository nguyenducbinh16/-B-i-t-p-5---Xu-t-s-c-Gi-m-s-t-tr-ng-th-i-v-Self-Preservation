package com.example.customerservice.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 🌍 Global Exception Handler
 * Xử lý tất cả các exception trong hệ thống
 * Đảm bảo response lỗi luôn có định dạng chuẩn
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // =============================================
    // 1. XỬ LÝ CUSTOM EXCEPTIONS
    // =============================================

    /**
     * Xử lý CustomerNotFoundException
     * HTTP Status: 404 NOT FOUND
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ApiResponseError> handleCustomerNotFoundException(
            CustomerNotFoundException ex) {

        log.error("❌ Customer not found: {}", ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Xử lý InvalidCredentialsException
     * HTTP Status: 401 UNAUTHORIZED
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponseError> handleInvalidCredentialsException(
            InvalidCredentialsException ex) {

        log.error("❌ Invalid credentials: {}", ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                ex.getMessage()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Xử lý DuplicateEmailException
     * HTTP Status: 409 CONFLICT
     */
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ApiResponseError> handleDuplicateEmailException(
            DuplicateEmailException ex) {

        log.error("❌ Duplicate email: {}", ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    // =============================================
    // 2. XỬ LÝ VALIDATION ERRORS
    // =============================================

    /**
     * Xử lý lỗi Validation
     * HTTP Status: 400 BAD REQUEST
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        log.error("❌ Validation failed: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    // =============================================
    // 3. XỬ LÝ CÁC EXCEPTION KHÁC
    // =============================================

    /**
     * Xử lý RuntimeException
     * HTTP Status: 400 BAD REQUEST
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponseError> handleRuntimeException(
            RuntimeException ex) {

        log.error("❌ RuntimeException: {}", ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý tất cả các Exception khác
     * HTTP Status: 500 INTERNAL SERVER ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseError> handleGlobalException(
            Exception ex) {

        log.error("❌ Unexpected error: ", ex);

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau."
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}