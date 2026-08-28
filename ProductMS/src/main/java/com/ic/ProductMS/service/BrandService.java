package com.ic.ProductMS.service;

import com.ic.ProductMS.dto.response.BrandResponseDTO;

import java.util.List;

public interface BrandService {

    List<BrandResponseDTO> getAllBrands();

    BrandResponseDTO getBrandById(Long id);
}
