package com.example.userservice.controller;

import com.example.userservice.dto.common.PageResponse;
import com.example.userservice.dto.request.UserRequestDTO;
import com.example.userservice.dto.response.InternalUserResponseDTO;
import com.example.userservice.dto.response.UserResponseDTO;
import com.example.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    // =============================================
    // 1. PUBLIC APIs - Cho Client (Frontend)
    // =============================================

    @GetMapping("/users/health-check")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok(userService.healthCheck());
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO user = userService.createUser(request);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/users/username/{username}")
    public ResponseEntity<UserResponseDTO> getUserByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }

    // ⭐ API PHÂN TRANG - CẤU TRÚC CHUẨN
    @GetMapping("/users")
    public ResponseEntity<PageResponse<UserResponseDTO>> getUsersWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        log.info("📥 [CONTROLLER] GET /users - page={}, size={}, sortBy={}, direction={}",
                page, size, sortBy, direction);

        // Tạo Sort object
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        // Tạo Pageable object
        Pageable pageable = PageRequest.of(page, size, sort);

        // Gọi Service
        Page<UserResponseDTO> userPage = userService.getUsersWithPagination(pageable);

        // Chuyển đổi sang PageResponse chuẩn
        PageResponse<UserResponseDTO> response = PageResponse.from(userPage);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/search")
    public ResponseEntity<List<UserResponseDTO>> searchUsers(@RequestParam String keyword) {
        return ResponseEntity.ok(userService.searchUsers(keyword));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDTO request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // =============================================
    // 2. INTERNAL APIs - Cho các Service khác gọi
    // ⭐ TIỀN TỐ /internal/ DÀNH RIÊNG CHO SERVICE
    // =============================================

    /**
     * API nội bộ để lấy thông tin user
     * CHỈ ĐƯỢC GỌI BỞI CÁC SERVICE KHÁC
     * Không được gọi từ Frontend
     */
    @GetMapping("/internal/users/{id}")
    public ResponseEntity<InternalUserResponseDTO> getInternalUserById(@PathVariable Long id) {
        log.info("🔒 [INTERNAL API] GET /internal/users/{} - Called by another service", id);

        InternalUserResponseDTO user = userService.getInternalUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * API nội bộ lấy danh sách user (có phân trang)
     * Dành cho service khác gọi
     */
    @GetMapping("/internal/users")
    public ResponseEntity<PageResponse<InternalUserResponseDTO>> getInternalUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("🔒 [INTERNAL API] GET /internal/users - page={}, size={}", page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userService.getUsersWithPagination(pageable);

        // Chuyển đổi User -> InternalUserResponseDTO
        Page<InternalUserResponseDTO> internalPage = userPage.map(user ->
                InternalUserResponseDTO.builder()
                        .id(user.getId())
                        .fullName(user.getFullName())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .phoneNumber(user.getPhoneNumber())
                        .isActive(user.getIsActive())
                        .build()
        );

        PageResponse<InternalUserResponseDTO> response = PageResponse.from(internalPage);

        return ResponseEntity.ok(response);
    }
}