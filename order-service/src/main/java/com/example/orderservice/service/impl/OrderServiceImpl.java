package com.example.orderservice.service.impl;

import com.example.orderservice.dto.request.OrderRequestDTO;
import com.example.orderservice.dto.response.OrderResponseDTO;
import com.example.orderservice.entity.Course;
import com.example.orderservice.entity.Order;
import com.example.orderservice.exception.CourseNotFoundException;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.repository.CourseRepository;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 📌 Order Service Implementation
 *
 * ✅ Tầng này chứa TOÀN BỘ logic nghiệp vụ
 * ✅ KHÔNG được viết logic ở Controller
 * ✅ KHÔNG được truy xuất database trực tiếp
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    // 🔥 Dependency Injection - Service chỉ gọi Repository, không tự query DB
    private final OrderRepository orderRepository;
    private final CourseRepository courseRepository;

    // =============================================
    // 1. XỬ LÝ NGHIỆP VỤ CHÍNH: CREATE ORDER
    // =============================================

    @Override
    public OrderResponseDTO createOrder(OrderRequestDTO request) {
        log.info("📝 [SERVICE] Bắt đầu tạo đơn hàng cho studentId: {}, courseId: {}",
                request.getStudentId(), request.getCourseId());

        // ════════════════════════════════════════════
        // BƯỚC 1: Kiểm tra khóa học có tồn tại không
        // ════════════════════════════════════════════
        log.info("🔍 [SERVICE] Kiểm tra khóa học với ID: {}", request.getCourseId());

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> {
                    log.error("❌ [SERVICE] Không tìm thấy khóa học với ID: {}", request.getCourseId());
                    return new CourseNotFoundException(request.getCourseId());
                });

        // Kiểm tra khóa học có đang hoạt động không
        if (!course.getIsActive()) {
            log.error("❌ [SERVICE] Khóa học đã bị vô hiệu hóa: {}", course.getName());
            throw new RuntimeException("Course is not available: " + course.getName());
        }

        log.info("✅ [SERVICE] Tìm thấy khóa học: {} - Giá: {}", course.getName(), course.getPrice());

        // ════════════════════════════════════════════
        // BƯỚC 2: Tạo đối tượng Order từ request
        // ════════════════════════════════════════════
        log.info("📦 [SERVICE] Tạo đối tượng Order");

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber()); // Tự sinh mã đơn hàng
        order.setCustomerId(request.getStudentId()); // studentId -> customerId
        order.setTotalAmount(course.getPrice());     // Giá khóa học
        order.setStatus("PENDING");                  // Trạng thái mặc định

        // ════════════════════════════════════════════
        // BƯỚC 3: Lưu vào database qua Repository
        // ════════════════════════════════════════════
        log.info("💾 [SERVICE] Lưu Order vào database");

        Order savedOrder = orderRepository.save(order);

        log.info("✅ [SERVICE] Order đã được lưu thành công với ID: {}", savedOrder.getId());

        // ════════════════════════════════════════════
        // BƯỚC 4: Chuyển đổi Entity -> DTO và trả về
        // ════════════════════════════════════════════
        return mapToResponseDTO(savedOrder, course);
    }

    // =============================================
    // 2. CÁC PHƯƠNG THỨC KHÁC
    // =============================================

    @Override
    public String healthCheck() {
        return "Order Service is Up";
    }

    @Override
    public OrderResponseDTO getOrderById(Long id) {
        log.info("🔍 [SERVICE] Lấy đơn hàng theo ID: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        // Lấy thông tin khóa học từ order (nếu cần)
        // Trong thực tế, bạn có thể lưu thêm courseId trong Order entity
        // Ở đây giả định lấy course đầu tiên (hoặc từ một bảng order_detail)
        Course course = courseRepository.findById(1L).orElse(null);

        return mapToResponseDTO(order, course);
    }

    @Override
    public List<OrderResponseDTO> getAllOrders() {
        log.info("📋 [SERVICE] Lấy tất cả đơn hàng");

        return orderRepository.findAll()
                .stream()
                .map(order -> {
                    // Lấy thông tin khóa học (giả định)
                    Course course = courseRepository.findById(1L).orElse(null);
                    return mapToResponseDTO(order, course);
                })
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponseDTO updateOrder(Long id, OrderRequestDTO request) {
        log.info("✏️ [SERVICE] Cập nhật đơn hàng với ID: {}", id);

        // Kiểm tra order tồn tại
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        // Kiểm tra khóa học mới
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new CourseNotFoundException(request.getCourseId()));

        // Cập nhật thông tin
        order.setCustomerId(request.getStudentId());
        order.setTotalAmount(course.getPrice());
        order.setStatus("UPDATED");

        Order updatedOrder = orderRepository.save(order);
        log.info("✅ [SERVICE] Order đã được cập nhật với ID: {}", id);

        return mapToResponseDTO(updatedOrder, course);
    }

    @Override
    public void deleteOrder(Long id) {
        log.info("🗑️ [SERVICE] Xóa đơn hàng với ID: {}", id);

        if (!orderRepository.existsById(id)) {
            throw new OrderNotFoundException(id);
        }

        orderRepository.deleteById(id);
        log.info("✅ [SERVICE] Order đã được xóa với ID: {}", id);
    }

    // =============================================
    // 3. PRIVATE HELPER METHODS
    // =============================================

    /**
     * Tạo mã đơn hàng ngẫu nhiên
     */
    private String generateOrderNumber() {
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD-" + random;
    }

    /**
     * Map Entity Order + Course -> OrderResponseDTO
     */
    private OrderResponseDTO mapToResponseDTO(Order order, Course course) {
        return OrderResponseDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .studentId(order.getCustomerId())
                .courseId(course != null ? course.getId() : null)
                .courseName(course != null ? course.getName() : "N/A")
                .coursePrice(course != null ? course.getPrice() : 0.0)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}