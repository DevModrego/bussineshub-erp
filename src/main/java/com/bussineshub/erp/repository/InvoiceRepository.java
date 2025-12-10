package com.bussineshub.erp.repository;

import com.bussineshub.erp.model.Invoice;
import com.bussineshub.erp.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones de base de datos con Factura
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    /**
     * Busca una factura por su número
     */
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    /**
     * Verifica si existe una factura con ese número
     */
    boolean existsByInvoiceNumber(String invoiceNumber);

    /**
     * Busca facturas por cliente
     */
    List<Invoice> findByCustomer(Customer customer);

    /**
     * Busca facturas por ID de cliente
     */
    List<Invoice> findByCustomerId(Long customerId);

    /**
     * Busca facturas por estado
     */
    List<Invoice> findByStatus(Invoice.InvoiceStatus status);

    /**
     * Busca facturas entre fechas
     */
    List<Invoice> findByIssueDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Busca facturas vencidas (fecha de vencimiento pasada y estado pendiente)
     */
    @Query("SELECT i FROM Invoice i WHERE i.dueDate < CURRENT_DATE AND i.status = 'PENDING'")
    List<Invoice> findOverdueInvoices();

    @Query("SELECT i FROM Invoice i WHERE i.status = 'PENDING'")
    List<Invoice> findPendingInvoices();

    /**
     * Busca facturas por cliente y estado
     */
    List<Invoice> findByCustomerIdAndStatus(Long customerId, Invoice.InvoiceStatus status);

    /**
     * Obtiene el último número de factura del año
     */
    @Query("SELECT i.invoiceNumber FROM Invoice i WHERE i.invoiceNumber LIKE :pattern ORDER BY i.invoiceNumber DESC")
    List<String> findLastInvoiceNumberByPattern(@Param("pattern") String pattern);

    /**
     * Calcula el total de ventas entre fechas
     */
    @Query("SELECT COALESCE(SUM(i.total), 0) FROM Invoice i WHERE i.issueDate BETWEEN :startDate AND :endDate AND i.status != 'CANCELLED'")
    BigDecimal calculateTotalSalesBetweenDates(@Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    /**
     * Calcula el total de ventas por cliente
     */
    @Query("SELECT COALESCE(SUM(i.total), 0) FROM Invoice i WHERE i.customer.id = :customerId AND i.status = 'PAID'")
    BigDecimal calculateTotalSalesByCustomer(@Param("customerId") Long customerId);

    /**
     * Busca facturas por múltiples criterios
     */
    @Query("SELECT i FROM Invoice i WHERE " +
            "(:customerId IS NULL OR i.customer.id = :customerId) AND " +
            "(:status IS NULL OR i.status = :status) AND " +
            "(:startDate IS NULL OR i.issueDate >= :startDate) AND " +
            "(:endDate IS NULL OR i.issueDate <= :endDate)")
    List<Invoice> searchInvoices(@Param("customerId") Long customerId,
                                 @Param("status") Invoice.InvoiceStatus status,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);

    /**
     * Cuenta facturas por estado
     */
    long countByStatus(Invoice.InvoiceStatus status);

    /**
     * Obtiene estadísticas de ventas del mes actual
     */
    @Query("SELECT COUNT(i), COALESCE(SUM(i.total), 0) FROM Invoice i WHERE " +
            "YEAR(i.issueDate) = YEAR(CURRENT_DATE) AND " +
            "MONTH(i.issueDate) = MONTH(CURRENT_DATE) AND " +
            "i.status != 'CANCELLED'")
    Object[] getCurrentMonthStats();
}