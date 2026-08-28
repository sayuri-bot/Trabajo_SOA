package com.ic.ProductMS.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDTO {

    @NotBlank(message = "El SKU es obligatorio")
    @Size(min = 12, max = 12, message = "El SKU debe tener exactamente 12 dígitos")
    @Pattern(regexp = "\\d{12}", message = "El SKU debe contener solo dígitos numéricos")
    private String sku;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(min = 2, max = 200, message = "El nombre debe tener entre 2 y 200 caracteres")
    private String name;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String description;

    @NotNull(message = "La categoría es obligatoria")
    private Long categoryId;

    @NotNull(message = "La marca es obligatoria")
    private Long brandId;

    @NotBlank(message = "El modelo es obligatorio")
    @Size(min = 1, max = 150, message = "El modelo debe tener entre 1 y 150 caracteres")
    private String model;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @Digits(integer = 8, fraction = 2, message = "El precio debe tener máximo 8 dígitos enteros y 2 decimales")
    private BigDecimal price;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    @NotNull(message = "Los meses de garantía son obligatorios")
    @Min(value = 0, message = "Los meses de garantía no pueden ser negativos")
    @Max(value = 120, message = "Los meses de garantía no pueden exceder 120 meses")
    private Integer warrantyMonths;

    @NotNull(message = "El estado activo es obligatorio")
    private Boolean active;
}
