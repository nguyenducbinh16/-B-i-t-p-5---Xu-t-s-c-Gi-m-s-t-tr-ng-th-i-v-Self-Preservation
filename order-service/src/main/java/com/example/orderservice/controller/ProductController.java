package com.example.orderservice.controller;

import com.example.orderservice.dto.request.ProductRequestDTO;
import com.example.orderservice.dto.response.ProductDetailDTO;
import com.example.orderservice.dto.response.ProductResponseDTO;
import com.example.orderservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ===== CLIENT APIs =====

    @GetMapping("/client/{id}")
    public ResponseEntity<ProductResponseDTO> getProductForClient(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductForClient(id));
    }

    @GetMapping("/client")
    public ResponseEntity<List<ProductResponseDTO>> getAllProductsForClient() {
        return ResponseEntity.ok(productService.getAllProductsForClient());
    }

    @GetMapping("/client/search")
    public ResponseEntity<List<ProductResponseDTO>> searchProducts(
            @RequestParam String name) {
        return ResponseEntity.ok(productService.searchProductsByName(name));
    }

    // ===== ADMIN APIs =====

    @GetMapping("/admin/{id}")
    public ResponseEntity<ProductDetailDTO> getProductForAdmin(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductForAdmin(id));
    }

    @GetMapping("/admin")
    public ResponseEntity<List<ProductDetailDTO>> getAllProductsForAdmin() {
        return ResponseEntity.ok(productService.getAllProductsForAdmin());
    }

    @PostMapping("/admin")
    public ResponseEntity<ProductDetailDTO> createProduct(
            @Valid @RequestBody ProductRequestDTO request) {
        ProductDetailDTO product = productService.createProduct(request);
        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<ProductDetailDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}