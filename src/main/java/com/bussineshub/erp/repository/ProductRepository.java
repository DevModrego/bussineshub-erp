package com.bussineshub.erp.repository;

import com.bussineshub.erp.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones de base de datos con Producto
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Busca un producto por su código
     */
    Optional<Product> findByCode(String code);

    /**
     * Verifica si existe un producto con ese código
     */
    boolean existsByCode(String code);

    /**
     * Busca productos por nombre (búsqueda parcial)
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Busca productos activos
     */
    List<Product> findByActiveTrue();

    /**
     * Busca productos por categoría
     */
    List<Product> findByCategory(String category);

    /**
     * Busca productos activos por categoría
     */
    List<Product> findByActiveTrueAndCategory(String category);

    /**
     * Busca productos con precio entre un rango
     */
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Busca productos con stock bajo (stock <= minStock)
     */
    @Query("SELECT p FROM Product p WHERE p.stock <= p.minStock AND p.active = true")
    List<Product> findLowStockProducts();

    /**
     * Busca productos sin stock
     */
    List<Product> findByStockLessThanEqual(Integer stock);

    /**
     * Busca todas las categorías únicas
     */
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.category IS NOT NULL ORDER BY p.category")
    List<String> findAllCategories();

    /**
     * Busca productos por múltiples criterios
     */
    @Query("SELECT p FROM Product p WHERE " +
            "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:category IS NULL OR p.category = :category) AND " +
            "(:active IS NULL OR p.active = :active)")
    List<Product> searchProducts(@Param("name") String name,
                                 @Param("category") String category,
                                 @Param("active") Boolean active);

    /**
     * Cuenta productos activos
     */
    long countByActiveTrue();

    /**
     * Cuenta productos por categoría
     */
    long countByCategory(String category);
}