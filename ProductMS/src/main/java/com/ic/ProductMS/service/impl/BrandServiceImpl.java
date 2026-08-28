package com.ic.ProductMS.service.impl;

import com.ic.ProductMS.dto.response.BrandResponseDTO;
import com.ic.ProductMS.entity.Brand;
import com.ic.ProductMS.exception.ResourceNotFoundException;
import com.ic.ProductMS.mapper.BrandMapper;
import com.ic.ProductMS.repository.BrandRepository;
import com.ic.ProductMS.service.BrandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    @Override
    public List<BrandResponseDTO> getAllBrands() {
        log.info("Listando todas las marcas");

        List<Brand> brands = brandRepository.findAll();

        return brands.stream()
                .map(brandMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BrandResponseDTO getBrandById(Long id) {
        log.info("Buscando marca por ID: {}", id);

        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("No se encontró la marca con ID: %d", id)
                ));

        return brandMapper.toResponseDTO(brand);
    }
}
