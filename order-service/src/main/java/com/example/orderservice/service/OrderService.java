package com.example.orderservice.service;

import com.example.orderservice.dto.request.OrderRequestDTO;
import com.example.orderservice.dto.response.OrderResponseDTO;

import java.util.List;

/**
 * 📌 Order Service Interface - Định nghĩa các phương thức xử lý nghiệp vụ
 * Tầng Service chứa logic nghiệp vụ, không liên quan đến database
 */
public interface OrderService {

    /**
     * Health check
     */
    String healthCheck();

    /**
     * Tạo đơn hàng mới
     * - Kiểm tra khóa học tồn tại
     * - Tính tổng tiền
     * - Lưu vào database
     * - Trả về OrderResponseDTO
     */
    OrderResponseDTO createOrder(OrderRequestDTO request);

    /**
     * Lấy đơn hàng theo ID
     */
    OrderResponseDTO getOrderById(Long id);

    /**
     * Lấy tất cả đơn hàng
     */
    List<OrderResponseDTO> getAllOrders();

    /**
     * Cập nhật đơn hàng
     */
    OrderResponseDTO updateOrder(Long id, OrderRequestDTO request);

    /**
     * Xóa đơn hàng (soft delete)
     */
    void deleteOrder(Long id);
}