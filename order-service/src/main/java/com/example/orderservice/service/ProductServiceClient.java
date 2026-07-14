package com.example.orderservice.service;

import com.example.orderservice.dto.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductServiceClient {

    @Autowired
    private DiscoveryClient discoveryClient;

    // Cách 1: Sử dụng RestTemplate (cách truyền thống)
    @Autowired
    private RestTemplate restTemplate;

    // Cách 2: Sử dụng RestClient (Spring Boot 3.2+)
    @Autowired
    private RestClient restClient;

    /**
     * Gọi Product Service để lấy thông tin sản phẩm theo ID
     * Sử dụng DiscoveryClient để tìm địa chỉ của Product Service từ Eureka
     */
    public Product getProductFromProductService(Long productId) {

        // ===== BƯỚC A: Hỏi Eureka lấy danh sách các instance của Product Service =====
        // Lưu ý: Tên service phải TRÙNG KHỚP với spring.application.name trong product-service
        List<ServiceInstance> instances = discoveryClient.getInstances("PRODUCT-SERVICE");

        // ===== BƯỚC B: Kiểm tra và xử lý lỗi nếu không có instance nào =====
        if (instances == null || instances.isEmpty()) {
            // Ném exception với status 503 Service Unavailable
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "PRODUCT-SERVICE hiện không khả dụng (Không tìm thấy instance nào)"
            );
        }

        // ===== BƯỚC C: Lấy instance đầu tiên (có thể cải tiến với Load Balancing) =====
        ServiceInstance productInstance = instances.get(0);

        // ===== BƯỚC D: Lấy URL của instance =====
        String baseUrl = productInstance.getUri().toString();
        System.out.println("📍 Product Service URL: " + baseUrl);

        // ===== BƯỚC E: Tạo URL hoàn chỉnh =====
        String targetUrl = baseUrl + "/api/products/" + productId;
        System.out.println("🔗 Gọi API: " + targetUrl);

        // ===== BƯỚC F: Thực hiện gọi API =====
        try {
            // Cách 1: Dùng RestTemplate
            return restTemplate.getForObject(targetUrl, Product.class);

            // Cách 2: Dùng RestClient (Spring Boot 3.2+)
            // return restClient.get()
            //     .uri(targetUrl)
            //     .retrieve()
            //     .body(Product.class);

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Không thể kết nối đến PRODUCT-SERVICE: " + e.getMessage()
            );
        }
    }

    /**
     * NÂNG CAO: Phiên bản có Load Balancing (chọn instance ngẫu nhiên)
     */
    public Product getProductFromProductServiceWithLoadBalance(Long productId) {
        List<ServiceInstance> instances = discoveryClient.getInstances("PRODUCT-SERVICE");

        if (instances == null || instances.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "PRODUCT-SERVICE hiện không khả dụng"
            );
        }

        // Chọn instance ngẫu nhiên để cân bằng tải
        int randomIndex = (int) (Math.random() * instances.size());
        ServiceInstance productInstance = instances.get(randomIndex);

        String targetUrl = productInstance.getUri().toString() + "/api/products/" + productId;

        return restTemplate.getForObject(targetUrl, Product.class);
    }
}