package com.ic.ProductMS.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO {
    private Long id;
    private String sku;
    private String name;
    private String description;
    private CategoryResponseDTO category;
    private BrandResponseDTO brand;
    private String model;
    private BigDecimal price;
    private Integer stock;
    private Integer warrantyMonths;
    private Boolean active;

    // Campos calculados por el Mapper
    private String displayName;      // brand + model + name
    private BigDecimal priceWithTax; // price * 1.18 (IGV)
    private Boolean available;       // stock > 0 && active
}
