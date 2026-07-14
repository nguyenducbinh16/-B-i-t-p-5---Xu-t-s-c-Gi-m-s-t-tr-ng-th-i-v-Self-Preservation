package com.example.orderservice.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 🌍 Global Exception Handler
 * Xử lý TẤT CẢ các ngoại lệ trong toàn hệ thống
 * Đảm bảo response luôn có định dạng chuẩn ApiResponseError
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String LOG_FORMAT = "Exception occurred: {} - {}";

    // =============================================
    // 1. XỬ LÝ CUSTOM EXCEPTIONS
    // =============================================

    /**
     * Xử lý ResourceNotFoundException (và các lớp con)
     * HTTP Status: 404 NOT FOUND
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseError> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {

        log.error(LOG_FORMAT, ex.getClass().getSimpleName(), ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.NOT_FOUND.value(),
                "RESOURCE_NOT_FOUND",
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Xử lý DuplicateResourceException
     * HTTP Status: 409 CONFLICT
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponseError> handleDuplicateResourceException(
            DuplicateResourceException ex, WebRequest request) {

        log.error(LOG_FORMAT, ex.getClass().getSimpleName(), ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.CONFLICT.value(),
                "RESOURCE_ALREADY_EXISTS",
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Xử lý BadRequestException
     * HTTP Status: 400 BAD REQUEST
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponseError> handleBadRequestException(
            BadRequestException ex, WebRequest request) {

        log.error(LOG_FORMAT, ex.getClass().getSimpleName(), ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.BAD_REQUEST.value(),
                "BAD_REQUEST",
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // =============================================
    // 2. XỬ LÝ VALIDATION ERRORS
    // =============================================

    /**
     * Xử lý lỗi Validation (từ @Valid)
     * HTTP Status: 400 BAD REQUEST
     * Trả về danh sách các field bị lỗi
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        log.error("Validation failed: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý lỗi ConstraintViolation (từ @Validated)
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponseError> handleConstraintViolationException(
            ConstraintViolationException ex, WebRequest request) {

        log.error("Constraint violation: {}", ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // =============================================
    // 3. XỬ LÝ SPRING FRAMEWORK EXCEPTIONS
    // =============================================

    /**
     * Xử lý lỗi Missing Request Parameter
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponseError> handleMissingParams(
            MissingServletRequestParameterException ex, WebRequest request) {

        log.error("Missing parameter: {}", ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.BAD_REQUEST.value(),
                "MISSING_PARAMETER",
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý lỗi Type Mismatch (VD: truyền String cho Long)
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponseError> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, WebRequest request) {

        log.error("Type mismatch: {}", ex.getMessage());

        String message = String.format("Tham số '%s' không hợp lệ. Yêu cầu kiểu %s",
                ex.getName(), ex.getRequiredType().getSimpleName());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.BAD_REQUEST.value(),
                "TYPE_MISMATCH",
                message,
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý lỗi JSON parse (sai format)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseError> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, WebRequest request) {

        log.error("Malformed JSON: {}", ex.getMessage());

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.BAD_REQUEST.value(),
                "MALFORMED_JSON",
                "Yêu cầu không đúng định dạng JSON",
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // =============================================
    // 4. XỬ LÝ DATABASE EXCEPTIONS
    // =============================================

    /**
     * Xử lý lỗi Data Integrity (VD: unique constraint violation)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponseError> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, WebRequest request) {

        log.error("Data integrity violation: {}", ex.getMessage());

        String message = "Dữ liệu không hợp lệ hoặc đã tồn tại";
        if (ex.getMessage().contains("unique constraint")) {
            message = "Dữ liệu đã tồn tại trong hệ thống";
        }

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.BAD_REQUEST.value(),
                "DATA_INTEGRITY_VIOLATION",
                message,
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // =============================================
    // 5. XỬ LÝ CÁC EXCEPTION KHÁC
    // =============================================

    /**
     * Xử lý tất cả các RuntimeException khác
     * HTTP Status: 500 INTERNAL SERVER ERROR
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponseError> handleRuntimeException(
            RuntimeException ex, WebRequest request) {

        log.error("RuntimeException: ", ex);

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_SERVER_ERROR",
                "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.",
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Xử lý tất cả các Exception khác (bao gồm các lỗi không mong đợi)
     * HTTP Status: 500 INTERNAL SERVER ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseError> handleGlobalException(
            Exception ex, WebRequest request) {

        log.error("Unexpected error: ", ex);

        ApiResponseError errorResponse = new ApiResponseError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_SERVER_ERROR",
                "Hệ thống đang gặp sự cố. Vui lòng thử lại sau.",
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}