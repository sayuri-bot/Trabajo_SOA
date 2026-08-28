package com.ic.ProductMS.mapper;

import com.ic.ProductMS.dto.response.BrandResponseDTO;
import com.ic.ProductMS.entity.Brand;
import org.springframework.stereotype.Component;

@Component
public class BrandMapper {

    public BrandResponseDTO toResponseDTO(Brand brand) {
        if (brand == null) {
            return null;
        }

        return BrandResponseDTO.builder()
                .id(brand.getId())
                .name(brand.getName())
                .country(brand.getCountry())
                .build();
    }
}
