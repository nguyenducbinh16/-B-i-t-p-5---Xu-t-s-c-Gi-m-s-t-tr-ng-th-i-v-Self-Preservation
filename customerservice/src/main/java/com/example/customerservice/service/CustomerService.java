package com.example.customerservice.service;

import com.example.customerservice.dto.request.CustomerLoginDTO;
import com.example.customerservice.dto.request.CustomerRequestDTO;
import com.example.customerservice.dto.response.CustomerResponseDTO;

import java.util.List;

/**
 * 📌 Customer Service Interface
 * Định nghĩa các phương thức xử lý nghiệp vụ
 */
public interface CustomerService {

    /**
     * Đăng ký khách hàng mới
     * ⭐ Mã hóa mật khẩu trước khi lưu
     */
    CustomerResponseDTO registerCustomer(CustomerRequestDTO request);

    /**
     * Đăng nhập
     * ⭐ Kiểm tra email và password
     */
    CustomerResponseDTO login(CustomerLoginDTO loginDTO);

    /**
     * Lấy khách hàng theo ID
     */
    CustomerResponseDTO getCustomerById(Long id);

    /**
     * Lấy tất cả khách hàng
     */
    List<CustomerResponseDTO> getAllCustomers();

    /**
     * Cập nhật thông tin khách hàng
     */
    CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO request);

    /**
     * Xóa khách hàng (soft delete)
     */
    void deleteCustomer(Long id);
}