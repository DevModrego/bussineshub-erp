package com.bussineshub.erp.dto;

import com.bussineshub.erp.model.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para mostrar información de producto
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    private Long id;
    private String code;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal cost;
    private Integer stock;
    private Integer minStock;
    private String category;
    private String unit;
    private Boolean active;
    private String imageUrl;
    private Boolean lowStock;
    private BigDecimal profitMargin;

    /**
     * Convierte una entidad Product a ProductDTO
     */
    public static ProductDTO fromEntity(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setCode(product.getCode());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setCost(product.getCost());
        dto.setStock(product.getStock());
        dto.setMinStock(product.getMinStock());
        dto.setCategory(product.getCategory());
        dto.setUnit(product.getUnit());
        dto.setActive(product.getActive());
        dto.setImageUrl(product.getImageUrl());
        dto.setLowStock(product.isLowStock());
        dto.setProfitMargin(product.getProfitMargin());
        return dto;
    }
}