package com.ic.ProductMS.controller;

import com.ic.ProductMS.dto.response.BrandResponseDTO;
import com.ic.ProductMS.service.BrandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/brands")
@RequiredArgsConstructor
@Slf4j
public class BrandController {

    private final BrandService brandService;

    @GetMapping
    public ResponseEntity<List<BrandResponseDTO>> getAllBrands() {
        log.info("GET /api/v1/brands - Listar todas las marcas");
        List<BrandResponseDTO> responses = brandService.getAllBrands();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrandResponseDTO> getBrandById(@PathVariable Long id) {
        log.info("GET /api/v1/brands/{} - Buscar marca por ID", id);
        BrandResponseDTO response = brandService.getBrandById(id);
        return ResponseEntity.ok(response);
    }
}
