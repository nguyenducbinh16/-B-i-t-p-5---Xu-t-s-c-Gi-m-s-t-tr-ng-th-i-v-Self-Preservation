package com.example.userservice.service;

import com.example.userservice.dto.request.UserRequestDTO;
import com.example.userservice.dto.response.InternalUserResponseDTO;
import com.example.userservice.dto.response.UserResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    // ===== PUBLIC APIs (Cho Client) =====

    String healthCheck();

    UserResponseDTO createUser(UserRequestDTO request);

    UserResponseDTO getUserById(Long id);

    UserResponseDTO getUserByUsername(String username);

    List<UserResponseDTO> getAllUsers();

    Page<UserResponseDTO> getUsersWithPagination(Pageable pageable); // ⭐ MỚI

    List<UserResponseDTO> searchUsers(String keyword);

    UserResponseDTO updateUser(Long id, UserRequestDTO request);

    void deleteUser(Long id);

    // ===== INTERNAL APIs (Cho các Service khác gọi) =====

    /**
     * Lấy thông tin user nội bộ (chỉ dành cho service khác)
     * Không lộ thông tin nhạy cảm
     */
    InternalUserResponseDTO getInternalUserById(Long id);
}