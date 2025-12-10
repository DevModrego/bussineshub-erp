package com.bussineshub.erp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para crear/actualizar producto
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 50)
    private String code;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 200)
    private String name;

    private String description;

    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    private BigDecimal price;

    @DecimalMin(value = "0.0", message = "El costo no puede ser negativo")
    private BigDecimal cost = BigDecimal.ZERO;

    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock = 0;

    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer minStock = 0;

    private String category;
    private String unit;
    private String imageUrl;
    private Boolean active = true;
}