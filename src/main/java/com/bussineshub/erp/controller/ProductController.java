package com.bussineshub.erp.controller;

import com.bussineshub.erp.dto.ProductDTO;
import com.bussineshub.erp.dto.ProductRequest;
import com.bussineshub.erp.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller para gestión de productos
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Gestión de inventario y productos")
public class ProductController {

    private final ProductService productService;

    /**
     * Obtiene todos los productos
     * GET /api/products
     */
    @GetMapping
    @Operation(summary = "Listar todos los productos")
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    /**
     * Obtiene solo productos activos
     * GET /api/products/active
     */
    @GetMapping("/active")
    @Operation(summary = "Listar productos activos")
    public ResponseEntity<List<ProductDTO>> getActiveProducts() {
        return ResponseEntity.ok(productService.getAllActiveProducts());
    }

    /**
     * Obtiene un producto por ID
     * GET /api/products/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(productService.getProductById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtiene un producto por código
     * GET /api/products/code/{code}
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "Obtener producto por código")
    public ResponseEntity<ProductDTO> getProductByCode(@PathVariable String code) {
        try {
            return ResponseEntity.ok(productService.getProductByCode(code));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Busca productos por nombre
     * GET /api/products/search?name=xxx
     */
    @GetMapping("/search")
    @Operation(summary = "Buscar productos por nombre")
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam String name) {
        return ResponseEntity.ok(productService.searchProductsByName(name));
    }

    /**
     * Obtiene productos por categoría
     * GET /api/products/category/{category}
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "Listar productos por categoría")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategory(category));
    }

    /**
     * Obtiene todas las categorías
     * GET /api/products/categories
     */
    @GetMapping("/categories")
    @Operation(summary = "Listar todas las categorías")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(productService.getAllCategories());
    }

    /**
     * Obtiene productos con stock bajo
     * GET /api/products/low-stock
     */
    @GetMapping("/low-stock")
    @Operation(summary = "Listar productos con stock bajo")
    public ResponseEntity<List<ProductDTO>> getLowStockProducts() {
        return ResponseEntity.ok(productService.getLowStockProducts());
    }

    /**
     * Crea un nuevo producto
     * POST /api/products
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    @Operation(summary = "Crear producto", description = "Solo ADMIN o MANAGER")
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductRequest request) {
        try {
            ProductDTO product = productService.createProduct(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(product);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Actualiza un producto existente
     * PUT /api/products/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    @Operation(summary = "Actualizar producto", description = "Solo ADMIN o MANAGER")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        try {
            ProductDTO product = productService.updateProduct(id, request);
            return ResponseEntity.ok(product);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Actualiza el stock de un producto
     * PATCH /api/products/{id}/stock
     */
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    @Operation(summary = "Actualizar stock", description = "Solo ADMIN o MANAGER")
    public ResponseEntity<ProductDTO> updateStock(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
        try {
            Integer quantity = request.get("quantity");
            ProductDTO product = productService.updateStock(id, quantity);
            return ResponseEntity.ok(product);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Desactiva un producto (soft delete)
     * DELETE /api/products/{id}/deactivate
     */
    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Desactivar producto", description = "Solo ADMIN")
    public ResponseEntity<Void> deactivateProduct(@PathVariable Long id) {
        try {
            productService.deactivateProduct(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Elimina un producto permanentemente
     * DELETE /api/products/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Eliminar producto permanentemente", description = "Solo ADMIN")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}