package com.ic.ProductMS.service;

import com.ic.ProductMS.dto.request.ProductRequestDTO;
import com.ic.ProductMS.dto.response.ProductResponseDTO;

import java.util.List;

public interface ProductService {

    // Operaciones CRUD principales
    ProductResponseDTO createProduct(ProductRequestDTO requestDTO);
    ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO);
    void deleteProduct(Long id);

    // Consultas
    ProductResponseDTO getProductById(Long id);
    ProductResponseDTO getProductBySku(String sku);
    List<ProductResponseDTO> getAllProducts();
    List<ProductResponseDTO> getProductsByCategory(Long categoryId);
    List<ProductResponseDTO> getProductsByBrand(Long brandId);
    List<ProductResponseDTO> getActiveProducts();

    // Validación auxiliar
    boolean existsBySku(String sku);
}
