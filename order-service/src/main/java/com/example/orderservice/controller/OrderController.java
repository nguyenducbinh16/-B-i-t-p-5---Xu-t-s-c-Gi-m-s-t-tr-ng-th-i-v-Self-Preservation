package com.example.orderservice.controller;

import com.example.orderservice.dto.common.BaseResponse;
import com.example.orderservice.dto.request.OrderRequestDTO;
import com.example.orderservice.dto.response.OrderResponseDTO;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 📌 Order Controller
 *
 * ✅ Tầng này CHỈ nhận request và trả về response
 * ✅ KHÔNG chứa logic nghiệp vụ
 * ✅ Gọi Service để xử lý
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    // 🔥 Dependency Injection - Controller chỉ gọi Service, không tự xử lý
    private final OrderService orderService;

    // =============================================
    // 1. API TẠO ĐƠN HÀNG - QUAN TRỌNG NHẤT
    // =============================================

    /**
     * API tạo đơn hàng mới
     * POST /api/v1/orders
     *
     * @param request OrderRequestDTO chứa studentId và courseId
     * @return BaseResponse<OrderResponseDTO> chứa thông tin đơn hàng vừa tạo
     */
    @PostMapping
    public ResponseEntity<BaseResponse<OrderResponseDTO>> createOrder(
            @Valid @RequestBody OrderRequestDTO request) {

        log.info("📥 [CONTROLLER] Nhận request tạo đơn hàng: studentId={}, courseId={}",
                request.getStudentId(), request.getCourseId());

        // ════════════════════════════════════════════
        // GỌI SERVICE ĐỂ XỬ LÝ NGHIỆP VỤ
        // ════════════════════════════════════════════
        OrderResponseDTO orderResponse = orderService.createOrder(request);

        log.info("✅ [CONTROLLER] Tạo đơn hàng thành công: orderId={}, orderNumber={}",
                orderResponse.getId(), orderResponse.getOrderNumber());

        // ════════════════════════════════════════════
        // TRẢ VỀ RESPONSE CHUẨN DÙNG BASERESPONSE
        // ════════════════════════════════════════════
        BaseResponse<OrderResponseDTO> response = BaseResponse.success(
                orderResponse,
                "Tạo đơn hàng thành công!",
                HttpStatus.CREATED.value() // 201 Created
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // =============================================
    // 2. CÁC API KHÁC
    // =============================================

    /**
     * Health check
     */
    @GetMapping("/health-check")
    public ResponseEntity<BaseResponse<String>> healthCheck() {
        log.info("📥 [CONTROLLER] Health check");

        String result = orderService.healthCheck();
        BaseResponse<String> response = BaseResponse.success(result, "Service is healthy");

        return ResponseEntity.ok(response);
    }

    /**
     * Lấy đơn hàng theo ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<OrderResponseDTO>> getOrderById(@PathVariable Long id) {
        log.info("📥 [CONTROLLER] Lấy đơn hàng với ID: {}", id);

        OrderResponseDTO orderResponse = orderService.getOrderById(id);

        BaseResponse<OrderResponseDTO> response = BaseResponse.success(
                orderResponse,
                "Lấy đơn hàng thành công!"
        );

        return ResponseEntity.ok(response);
    }


    /**
     * Lấy tất cả đơn hàng
     */
    @GetMapping
    public ResponseEntity<BaseResponse<List<OrderResponseDTO>>> getAllOrders() {
        log.info("📥 [CONTROLLER] Lấy tất cả đơn hàng");

        List<OrderResponseDTO> orders = orderService.getAllOrders();

        BaseResponse<List<OrderResponseDTO>> response = BaseResponse.success(
                orders,
                "Lấy danh sách đơn hàng thành công!"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Cập nhật đơn hàng
     */
    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<OrderResponseDTO>> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderRequestDTO request) {

        log.info("📥 [CONTROLLER] Cập nhật đơn hàng với ID: {}", id);

        OrderResponseDTO orderResponse = orderService.updateOrder(id, request);

        BaseResponse<OrderResponseDTO> response = BaseResponse.success(
                orderResponse,
                "Cập nhật đơn hàng thành công!"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Xóa đơn hàng
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deleteOrder(@PathVariable Long id) {
        log.info("📥 [CONTROLLER] Xóa đơn hàng với ID: {}", id);

        orderService.deleteOrder(id);

        BaseResponse<Void> response = BaseResponse.success(
                "Xóa đơn hàng thành công!"
        );

        return ResponseEntity.ok(response);
    }
}