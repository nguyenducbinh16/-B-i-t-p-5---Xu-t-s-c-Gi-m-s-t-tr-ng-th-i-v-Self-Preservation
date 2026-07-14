package com.example.customerservice.controller;

import com.example.customerservice.dto.request.CustomerLoginDTO;
import com.example.customerservice.dto.request.CustomerRequestDTO;
import com.example.customerservice.dto.response.CustomerResponseDTO;
import com.example.customerservice.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 📌 Customer Controller
 * Chỉ nhận request và trả về response
 * KHÔNG chứa logic nghiệp vụ
 */
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;

    // =============================================
    // 1. REGISTER - ĐĂNG KÝ
    // =============================================

    /**
     * API đăng ký khách hàng mới
     * POST /api/v1/customers/register
     */
    @PostMapping("/register")
    public ResponseEntity<CustomerResponseDTO> registerCustomer(
            @Valid @RequestBody CustomerRequestDTO request) {

        log.info("📥 [CONTROLLER] Register customer: {}", request.getEmail());

        CustomerResponseDTO response = customerService.registerCustomer(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // =============================================
    // 2. LOGIN - ĐĂNG NHẬP
    // =============================================

    /**
     * API đăng nhập
     * POST /api/v1/customers/login
     */
    @PostMapping("/login")
    public ResponseEntity<CustomerResponseDTO> login(
            @Valid @RequestBody CustomerLoginDTO loginDTO) {

        log.info("📥 [CONTROLLER] Login attempt: {}", loginDTO.getEmail());

        CustomerResponseDTO response = customerService.login(loginDTO);

        return ResponseEntity.ok(response);
    }

    // =============================================
    // 3. GET CUSTOMER BY ID
    // =============================================

    /**
     * Lấy thông tin khách hàng theo ID
     * GET /api/v1/customers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(@PathVariable Long id) {

        log.info("📥 [CONTROLLER] Get customer by ID: {}", id);

        CustomerResponseDTO response = customerService.getCustomerById(id);

        return ResponseEntity.ok(response);
    }

    // =============================================
    // 4. GET ALL CUSTOMERS
    // =============================================

    /**
     * Lấy tất cả khách hàng
     * GET /api/v1/customers
     */
    @GetMapping
    public ResponseEntity<List<CustomerResponseDTO>> getAllCustomers() {

        log.info("📥 [CONTROLLER] Get all customers");

        List<CustomerResponseDTO> responses = customerService.getAllCustomers();

        return ResponseEntity.ok(responses);
    }

    // =============================================
    // 5. UPDATE CUSTOMER
    // =============================================

    /**
     * Cập nhật thông tin khách hàng
     * PUT /api/v1/customers/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequestDTO request) {

        log.info("📥 [CONTROLLER] Update customer with ID: {}", id);

        CustomerResponseDTO response = customerService.updateCustomer(id, request);

        return ResponseEntity.ok(response);
    }

    // =============================================
    // 6. DELETE CUSTOMER
    // =============================================

    /**
     * Xóa khách hàng (soft delete)
     * DELETE /api/v1/customers/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {

        log.info("📥 [CONTROLLER] Delete customer with ID: {}", id);

        customerService.deleteCustomer(id);

        return ResponseEntity.noContent().build();
    }
}