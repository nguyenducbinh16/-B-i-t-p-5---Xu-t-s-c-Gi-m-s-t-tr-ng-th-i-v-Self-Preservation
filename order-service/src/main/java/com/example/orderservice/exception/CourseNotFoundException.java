package com.example.orderservice.exception;

/**
 * 📌 Course Not Found Exception - Lỗi khi không tìm thấy khóa học
 * Kế thừa từ ResourceNotFoundException để tái sử dụng
 */
public class CourseNotFoundException extends ResourceNotFoundException {

    public CourseNotFoundException(Long id) {
        super("Course", "ID", id);
    }

    public CourseNotFoundException(String fieldName, Object fieldValue) {
        super("Course", fieldName, fieldValue);
    }

    public CourseNotFoundException(String message) {
        super(message);
    }
}