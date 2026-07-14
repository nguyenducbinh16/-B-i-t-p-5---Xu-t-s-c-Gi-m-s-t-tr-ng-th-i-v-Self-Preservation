package com.example.customerservice.repository;

import com.example.customerservice.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 📌 Customer Repository
 * Truy xuất dữ liệu khách hàng từ database
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Tìm khách hàng theo email
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Kiểm tra email đã tồn tại
     */
    boolean existsByEmail(String email);

    /**
     * Tìm khách hàng theo email và password
     */
    Optional<Customer> findByEmailAndPassword(String email, String password);
}