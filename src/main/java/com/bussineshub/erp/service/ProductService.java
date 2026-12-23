package com.bussineshub.erp.service;

import com.bussineshub.erp.dto.ProductDTO;
import com.bussineshub.erp.dto.ProductRequest;
import com.bussineshub.erp.model.Product;
import com.bussineshub.erp.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de lógica de negocio para Productos
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Crea un nuevo producto
     */
    public ProductDTO createProduct(ProductRequest request) {
        // Validar que el código no exista
        if (productRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Ya existe un producto con el código: " + request.getCode());
        }

        Product product = new Product();
        mapRequestToEntity(request, product);

        product = productRepository.save(product);
        return ProductDTO.fromEntity(product);
    }

    /**
     * Actualiza un producto existente
     */
    public ProductDTO updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));

        // Validar código único si cambió
        if (!product.getCode().equals(request.getCode()) &&
                productRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Ya existe un producto con el código: " + request.getCode());
        }

        mapRequestToEntity(request, product);
        product = productRepository.save(product);
        return ProductDTO.fromEntity(product);
    }

    /**
     * Obtiene un producto por ID
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        return ProductDTO.fromEntity(product);
    }

    /**
     * Obtiene un producto por código
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductByCode(String code) {
        Product product = productRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con código: " + code));
        return ProductDTO.fromEntity(product);
    }

    /**
     * Lista todos los productos activos
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllActiveProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(ProductDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lista todos los productos
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Busca productos por nombre
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream()
                .map(ProductDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene productos por categoría
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(String category) {
        return productRepository.findByActiveTrueAndCategory(category).stream()
                .map(ProductDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene productos con stock bajo
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getLowStockProducts() {
        return productRepository.findLowStockProducts().stream()
                .map(ProductDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene todas las categorías
     */
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }

    /**
     * Actualiza el stock de un producto
     */
    public ProductDTO updateStock(Long id, Integer quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));

        int newStock = Math.addExact(product.getStock(), quantity);
        if (newStock < 0) {
            throw new RuntimeException("Stock insuficiente. Stock actual: " + product.getStock());
        }

        product.setStock(newStock);
        product = productRepository.save(product);
        return ProductDTO.fromEntity(product);
    }

    /**
     * Desactiva un producto (soft delete)
     */
    public void deactivateProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        product.setActive(false);
        productRepository.save(product);
    }

    /**
     * Elimina un producto permanentemente
     */
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado con id: " + id);
        }
        productRepository.deleteById(id);
    }

    /**
     * Mapea los datos del request a la entidad
     */
    private void mapRequestToEntity(ProductRequest request, Product product) {
        product.setCode(request.getCode());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCost(request.getCost());
        product.setStock(request.getStock());
        product.setMinStock(request.getMinStock());
        product.setCategory(request.getCategory());
        product.setUnit(request.getUnit());
        product.setImageUrl(request.getImageUrl());
        product.setActive(request.getActive());
    }
}
