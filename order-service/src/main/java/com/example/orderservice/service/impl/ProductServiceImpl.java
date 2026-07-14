package com.example.orderservice.service.impl;

import com.example.orderservice.dto.request.ProductRequestDTO;
import com.example.orderservice.dto.response.ProductDetailDTO;
import com.example.orderservice.dto.response.ProductResponseDTO;
import com.example.orderservice.entity.Product;
import com.example.orderservice.exception.ProductNotFoundException;
import com.example.orderservice.repository.ProductRepository;
import com.example.orderservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    // ===== CLIENT APIs =====

    @Override
    public ProductResponseDTO getProductForClient(Long id) {
        log.info("Fetching product for client with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        return mapToResponseDTO(product);
    }

    @Override
    public List<ProductResponseDTO> getAllProductsForClient() {
        log.info("Fetching all active products for client");

        return productRepository.findByIsActiveTrue()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponseDTO> searchProductsByName(String name) {
        log.info("Searching products by name: {}", name);

        return productRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ===== ADMIN APIs =====

    @Override
    public ProductDetailDTO getProductForAdmin(Long id) {
        log.info("Fetching product for admin with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        return mapToDetailDTO(product);
    }

    @Override
    public List<ProductDetailDTO> getAllProductsForAdmin() {
        log.info("Fetching all products for admin");

        return productRepository.findAll()
                .stream()
                .map(this::mapToDetailDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProductDetailDTO createProduct(ProductRequestDTO request) {
        log.info("Creating new product with SKU: {}", request.getSku());

        // Kiểm tra SKU đã tồn tại
        if (productRepository.findBySku(request.getSku()).isPresent()) {
            throw new RuntimeException("Product with SKU " + request.getSku() + " already exists");
        }

        Product product = new Product();
        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setImportPrice(request.getImportPrice());
        product.setSellPrice(request.getSellPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setDescription(request.getDescription());
        product.setSupplier(request.getSupplier());
        product.setIsActive(true);

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());

        return mapToDetailDTO(savedProduct);
    }

    @Override
    public ProductDetailDTO updateProduct(Long id, ProductRequestDTO request) {
        log.info("Updating product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setImportPrice(request.getImportPrice());
        product.setSellPrice(request.getSellPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setDescription(request.getDescription());
        product.setSupplier(request.getSupplier());

        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully with ID: {}", id);

        return mapToDetailDTO(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        // Soft delete
        product.setIsActive(false);
        productRepository.save(product);

        log.info("Product deactivated successfully with ID: {}", id);
    }

    // ===== MAPPING METHODS =====

    private ProductResponseDTO mapToResponseDTO(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .sellPrice(product.getSellPrice())
                .description(product.getDescription())
                .build();
    }

    private ProductDetailDTO mapToDetailDTO(Product product) {
        return ProductDetailDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .importPrice(product.getImportPrice())
                .sellPrice(product.getSellPrice())
                .stockQuantity(product.getStockQuantity())
                .description(product.getDescription())
                .supplier(product.getSupplier())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .isActive(product.getIsActive())
                .build();
    }
}