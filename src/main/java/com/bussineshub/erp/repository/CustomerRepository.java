package com.bussineshub.erp.repository;

import com.bussineshub.erp.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones de base de datos con Cliente
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Busca un cliente por número de documento
     */
    Optional<Customer> findByDocumentNumber(String documentNumber);

    /**
     * Verifica si existe un cliente con ese documento
     */
    boolean existsByDocumentNumber(String documentNumber);

    /**
     * Busca clientes por nombre (búsqueda parcial)
     */
    List<Customer> findByNameContainingIgnoreCase(String name);

    /**
     * Busca clientes por email
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Busca clientes activos
     */
    List<Customer> findByActiveTrue();

    /**
     * Busca clientes por tipo
     */
    List<Customer> findByCustomerType(Customer.CustomerType customerType);

    /**
     * Busca clientes por ciudad
     */
    List<Customer> findByCity(String city);

    /**
     * Busca clientes por país
     */
    List<Customer> findByCountry(String country);

    /**
     * Busca clientes por tipo de documento
     */
    List<Customer> findByDocumentType(Customer.DocumentType documentType);

    /**
     * Busca clientes activos por tipo
     */
    List<Customer> findByActiveTrueAndCustomerType(Customer.CustomerType customerType);

    /**
     * Búsqueda avanzada por múltiples criterios
     */
    @Query("SELECT c FROM Customer c WHERE " +
            "(:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:city IS NULL OR LOWER(c.city) = LOWER(:city)) AND " +
            "(:customerType IS NULL OR c.customerType = :customerType) AND " +
            "(:active IS NULL OR c.active = :active)")
    List<Customer> searchCustomers(@Param("name") String name,
                                   @Param("city") String city,
                                   @Param("customerType") Customer.CustomerType customerType,
                                   @Param("active") Boolean active);

    /**
     * Obtiene todas las ciudades únicas
     */
    @Query("SELECT DISTINCT c.city FROM Customer c WHERE c.city IS NOT NULL ORDER BY c.city")
    List<String> findAllCities();

    /**
     * Cuenta clientes activos
     */
    long countByActiveTrue();

    /**
     * Cuenta clientes por tipo
     */
    long countByCustomerType(Customer.CustomerType customerType);
}