package com.example.orderservice.service;

import com.example.orderservice.dto.request.ProductRequestDTO;
import com.example.orderservice.dto.response.ProductDetailDTO;
import com.example.orderservice.dto.response.ProductResponseDTO;

import java.util.List;

public interface ProductService {

    // Client APIs
    ProductResponseDTO getProductForClient(Long id);
    List<ProductResponseDTO> getAllProductsForClient();
    List<ProductResponseDTO> searchProductsByName(String name);

    // Admin APIs
    ProductDetailDTO getProductForAdmin(Long id);
    List<ProductDetailDTO> getAllProductsForAdmin();
    ProductDetailDTO createProduct(ProductRequestDTO request);
    ProductDetailDTO updateProduct(Long id, ProductRequestDTO request);
    void deleteProduct(Long id);
}