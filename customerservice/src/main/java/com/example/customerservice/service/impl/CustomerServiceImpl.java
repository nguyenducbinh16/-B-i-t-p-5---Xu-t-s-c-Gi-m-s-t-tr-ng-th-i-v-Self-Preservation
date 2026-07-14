package com.example.customerservice.service.impl;

import com.example.customerservice.dto.request.CustomerLoginDTO;
import com.example.customerservice.dto.request.CustomerRequestDTO;
import com.example.customerservice.dto.response.CustomerResponseDTO;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.exception.CustomerNotFoundException;
import com.example.customerservice.exception.DuplicateEmailException;
import com.example.customerservice.exception.InvalidCredentialsException;
import com.example.customerservice.repository.CustomerRepository;
import com.example.customerservice.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 📌 Customer Service Implementation
 * Chứa toàn bộ logic nghiệp vụ
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    // =============================================
    // 1. REGISTER - ĐĂNG KÝ KHÁCH HÀNG
    // =============================================

    @Override
    public CustomerResponseDTO registerCustomer(CustomerRequestDTO request) {
        log.info("📝 [SERVICE] Registering new customer: {}", request.getEmail());

        // ════════════════════════════════════════════
        // BƯỚC 1: Kiểm tra email đã tồn tại
        // ════════════════════════════════════════════
        if (customerRepository.existsByEmail(request.getEmail())) {
            log.error("❌ [SERVICE] Email already exists: {}", request.getEmail());
            throw new DuplicateEmailException(request.getEmail());
        }

        // ════════════════════════════════════════════
        // BƯỚC 2: Tạo Customer và mã hóa mật khẩu
        // ════════════════════════════════════════════
        Customer customer = new Customer();
        customer.setFullName(request.getFullName());
        customer.setEmail(request.getEmail());

        // ⭐ QUAN TRỌNG: Mã hóa mật khẩu trước khi lưu
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        customer.setPassword(encodedPassword);
        log.info("🔐 [SERVICE] Password encoded successfully");

        customer.setAddress(request.getAddress());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setIsActive(true);

        // ════════════════════════════════════════════
        // BƯỚC 3: Lưu vào database
        // ════════════════════════════════════════════
        Customer savedCustomer = customerRepository.save(customer);
        log.info("✅ [SERVICE] Customer registered successfully with ID: {}", savedCustomer.getId());

        // ════════════════════════════════════════════
        // BƯỚC 4: Trả về Response (KHÔNG có password)
        // ════════════════════════════════════════════
        return mapToResponse(savedCustomer);
    }

    // =============================================
    // 2. LOGIN - ĐĂNG NHẬP
    // =============================================

    @Override
    public CustomerResponseDTO login(CustomerLoginDTO loginDTO) {
        log.info("🔑 [SERVICE] Login attempt for email: {}", loginDTO.getEmail());

        // ════════════════════════════════════════════
        // BƯỚC 1: Tìm khách hàng theo email
        // ════════════════════════════════════════════
        Customer customer = customerRepository.findByEmail(loginDTO.getEmail())
                .orElseThrow(() -> {
                    log.error("❌ [SERVICE] Email not found: {}", loginDTO.getEmail());
                    return new InvalidCredentialsException();
                });

        // ════════════════════════════════════════════
        // BƯỚC 2: Kiểm tra mật khẩu (so sánh mã hóa)
        // ════════════════════════════════════════════
        boolean passwordMatches = passwordEncoder.matches(
                loginDTO.getPassword(),
                customer.getPassword()
        );

        if (!passwordMatches) {
            log.error("❌ [SERVICE] Invalid password for email: {}", loginDTO.getEmail());
            throw new InvalidCredentialsException();
        }

        log.info("✅ [SERVICE] Login successful for email: {}", loginDTO.getEmail());

        // ════════════════════════════════════════════
        // BƯỚC 3: Trả về Response (KHÔNG có password)
        // ════════════════════════════════════════════
        return mapToResponse(customer);
    }

    // =============================================
    // 3. GET CUSTOMER BY ID
    // =============================================

    @Override
    public CustomerResponseDTO getCustomerById(Long id) {
        log.info("🔍 [SERVICE] Fetching customer by ID: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ [SERVICE] Customer not found with ID: {}", id);
                    return new CustomerNotFoundException(id);
                });

        log.info("✅ [SERVICE] Customer found: {}", customer.getEmail());
        return mapToResponse(customer);
    }

    // =============================================
    // 4. GET ALL CUSTOMERS
    // =============================================

    @Override
    public List<CustomerResponseDTO> getAllCustomers() {
        log.info("📋 [SERVICE] Fetching all customers");

        return customerRepository.findAll()
                .stream()
                .filter(Customer::getIsActive)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =============================================
    // 5. UPDATE CUSTOMER
    // =============================================

    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO request) {
        log.info("✏️ [SERVICE] Updating customer with ID: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ [SERVICE] Customer not found with ID: {}", id);
                    return new CustomerNotFoundException(id);
                });

        // Cập nhật thông tin
        customer.setFullName(request.getFullName());
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());
        customer.setPhoneNumber(request.getPhoneNumber());

        // Nếu có password mới, mã hóa và cập nhật
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            customer.setPassword(encodedPassword);
            log.info("🔐 [SERVICE] Password updated and encoded");
        }

        Customer updatedCustomer = customerRepository.save(customer);
        log.info("✅ [SERVICE] Customer updated successfully with ID: {}", id);

        return mapToResponse(updatedCustomer);
    }

    // =============================================
    // 6. DELETE CUSTOMER (SOFT DELETE)
    // =============================================

    @Override
    public void deleteCustomer(Long id) {
        log.info("🗑️ [SERVICE] Deleting customer with ID: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ [SERVICE] Customer not found with ID: {}", id);
                    return new CustomerNotFoundException(id);
                });

        // Soft delete - chỉ đánh dấu inactive
        customer.setIsActive(false);
        customerRepository.save(customer);

        log.info("✅ [SERVICE] Customer deactivated successfully with ID: {}", id);
    }

    // =============================================
    // 7. HELPER - MAP TO RESPONSE DTO
    // =============================================

    /**
     * Map Entity → Response DTO
     * ⭐ KHÔNG bao gồm password
     */
    private CustomerResponseDTO mapToResponse(Customer customer) {
        return CustomerResponseDTO.builder()
                .id(customer.getId())
                .fullName(customer.getFullName())
                .email(customer.getEmail())
                .address(customer.getAddress())
                .phoneNumber(customer.getPhoneNumber())
                .isActive(customer.getIsActive())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}