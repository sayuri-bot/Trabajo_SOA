package com.ic.ProductMS.mapper;

import com.ic.ProductMS.dto.request.ProductRequestDTO;
import com.ic.ProductMS.dto.response.ProductResponseDTO;
import com.ic.ProductMS.entity.Brand;
import com.ic.ProductMS.entity.Category;
import com.ic.ProductMS.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private static final BigDecimal IGV_FACTOR = new BigDecimal("1.18");

    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;

    public Product toEntity(ProductRequestDTO requestDTO, Category category, Brand brand) {
        if (requestDTO == null) {
            return null;
        }

        return Product.builder()
                .sku(requestDTO.getSku())
                .name(requestDTO.getName())
                .description(requestDTO.getDescription())
                .category(category)
                .brand(brand)
                .model(requestDTO.getModel())
                .price(requestDTO.getPrice())
                .stock(requestDTO.getStock())
                .warrantyMonths(requestDTO.getWarrantyMonths())
                .active(requestDTO.getActive())
                .build();
    }

    public ProductResponseDTO toResponseDTO(Product product) {
        if (product == null) {
            return null;
        }

        return ProductResponseDTO.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .category(categoryMapper.toResponseDTO(product.getCategory()))
                .brand(brandMapper.toResponseDTO(product.getBrand()))
                .model(product.getModel())
                .price(product.getPrice())
                .stock(product.getStock())
                .warrantyMonths(product.getWarrantyMonths())
                .active(product.getActive())
                .displayName(buildDisplayName(product))
                .priceWithTax(calculatePriceWithTax(product.getPrice()))
                .available(isAvailable(product))
                .build();
    }

    public void updateEntityFromRequest(ProductRequestDTO requestDTO, Product product,
                                        Category category, Brand brand) {
        if (requestDTO == null || product == null) {
            return;
        }

        product.setSku(requestDTO.getSku());
        product.setName(requestDTO.getName());
        product.setDescription(requestDTO.getDescription());
        product.setCategory(category);
        product.setBrand(brand);
        product.setModel(requestDTO.getModel());
        product.setPrice(requestDTO.getPrice());
        product.setStock(requestDTO.getStock());
        product.setWarrantyMonths(requestDTO.getWarrantyMonths());
        product.setActive(requestDTO.getActive());
    }

    private String buildDisplayName(Product product) {
        return String.format("%s %s — %s",
                product.getBrand().getName(),
                product.getModel(),
                product.getName());
    }

    private BigDecimal calculatePriceWithTax(BigDecimal price) {
        if (price == null) {
            return null;
        }
        return price.multiply(IGV_FACTOR).setScale(2, RoundingMode.HALF_UP);
    }

    private Boolean isAvailable(Product product) {
        return product.getStock() != null
                && product.getStock() > 0
                && Boolean.TRUE.equals(product.getActive());
    }
}
