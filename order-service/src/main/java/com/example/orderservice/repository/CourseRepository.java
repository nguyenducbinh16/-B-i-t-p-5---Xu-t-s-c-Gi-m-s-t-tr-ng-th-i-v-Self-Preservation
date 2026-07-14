package com.example.orderservice.repository;

import com.example.orderservice.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 📌 Course Repository - Truy xuất dữ liệu khóa học
 * Chỉ chứa các phương thức truy vấn database
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    /**
     * Tìm khóa học theo mã code
     */
    Optional<Course> findByCode(String code);

    /**
     * Tìm khóa học theo tên (tìm kiếm gần đúng)
     */
    List<Course> findByNameContainingIgnoreCase(String name);

    /**
     * Tìm các khóa học đang hoạt động
     */
    List<Course> findByIsActiveTrue();

    /**
     * Kiểm tra khóa học có tồn tại và đang hoạt động không
     */
    boolean existsByIdAndIsActiveTrue(Long id);
}