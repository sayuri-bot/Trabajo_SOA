package com.ic.ProductMS.controller;

import com.ic.ProductMS.dto.request.ProductRequestDTO;
import com.ic.ProductMS.dto.response.ProductResponseDTO;
import com.ic.ProductMS.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Valid @RequestBody ProductRequestDTO requestDTO) {
        log.info("POST /api/v1/products - Crear producto con SKU: {}", requestDTO.getSku());
        ProductResponseDTO response = productService.createProduct(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO requestDTO) {
        log.info("PUT /api/v1/products/{} - Actualizar producto", id);
        ProductResponseDTO response = productService.updateProduct(id, requestDTO);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("DELETE /api/v1/products/{} - Eliminar producto", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        log.info("GET /api/v1/products/{} - Buscar por ID", id);
        ProductResponseDTO response = productService.getProductById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductResponseDTO> getProductBySku(@PathVariable String sku) {
        log.info("GET /api/v1/products/sku/{} - Buscar por SKU", sku);
        ProductResponseDTO response = productService.getProductBySku(sku);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        log.info("GET /api/v1/products - Listar todos los productos");
        List<ProductResponseDTO> responses = productService.getAllProducts();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByCategory(
            @PathVariable Long categoryId) {
        log.info("GET /api/v1/products/category/{} - Listar por categoría", categoryId);
        List<ProductResponseDTO> responses = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/brand/{brandId}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByBrand(
            @PathVariable Long brandId) {
        log.info("GET /api/v1/products/brand/{} - Listar por marca", brandId);
        List<ProductResponseDTO> responses = productService.getProductsByBrand(brandId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/active")
    public ResponseEntity<List<ProductResponseDTO>> getActiveProducts() {
        log.info("GET /api/v1/products/active - Listar productos activos");
        List<ProductResponseDTO> responses = productService.getActiveProducts();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/check-sku")
    public ResponseEntity<Boolean> existsBySku(@RequestParam String sku) {
        log.info("GET /api/v1/products/check-sku?sku={} - Verificar existencia", sku);
        boolean exists = productService.existsBySku(sku);
        return ResponseEntity.ok(exists);
    }
}
