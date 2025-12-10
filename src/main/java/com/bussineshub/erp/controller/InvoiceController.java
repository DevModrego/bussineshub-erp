package com.bussineshub.erp.controller;

import com.bussineshub.erp.dto.InvoiceDTO;
import com.bussineshub.erp.dto.InvoiceRequest;
import com.bussineshub.erp.model.Invoice;
import com.bussineshub.erp.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller para gestión de facturas
 */
@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
@Tag(name = "Facturas", description = "Gestión de facturación")
@SecurityRequirement(name = "bearerAuth")
public class InvoiceController {

    private final InvoiceService invoiceService;

    /**
     * Obtiene todas las facturas
     * GET /api/invoices
     */
    @GetMapping
    @Operation(summary = "Listar todas las facturas")
    public ResponseEntity<List<InvoiceDTO>> getAllInvoices() {
        return ResponseEntity.ok(invoiceService.getAllInvoices());
    }

    /**
     * Obtiene una factura por ID
     * GET /api/invoices/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener factura por ID")
    public ResponseEntity<InvoiceDTO> getInvoiceById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(invoiceService.getInvoiceById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtiene una factura por número
     * GET /api/invoices/number/{invoiceNumber}
     */
    @GetMapping("/number/{invoiceNumber}")
    @Operation(summary = "Obtener factura por número")
    public ResponseEntity<InvoiceDTO> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        try {
            return ResponseEntity.ok(invoiceService.getInvoiceByNumber(invoiceNumber));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtiene facturas por cliente
     * GET /api/invoices/customer/{customerId}
     */
    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Listar facturas de un cliente")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(invoiceService.getInvoicesByCustomer(customerId));
    }

    /**
     * Obtiene facturas por estado
     * GET /api/invoices/status/{status}
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Listar facturas por estado")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesByStatus(@PathVariable Invoice.InvoiceStatus status) {
        return ResponseEntity.ok(invoiceService.getInvoicesByStatus(status));
    }

    /**
     * Obtiene facturas entre fechas
     * GET /api/invoices/between?start=2024-01-01&end=2024-12-31
     */
    @GetMapping("/between")
    @Operation(summary = "Listar facturas entre fechas")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesBetweenDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(invoiceService.getInvoicesBetweenDates(start, end));
    }

    /**
     * Obtiene facturas vencidas
     * GET /api/invoices/overdue
     */
    @GetMapping("/overdue")
    @Operation(summary = "Listar facturas vencidas")
    public ResponseEntity<List<InvoiceDTO>> getOverdueInvoices() {
        return ResponseEntity.ok(invoiceService.getOverdueInvoices());
    }

    /**
     * Calcula total de ventas entre fechas
     * GET /api/invoices/sales?start=2024-01-01&end=2024-12-31
     */
    @GetMapping("/sales")
    @Operation(summary = "Calcular total de ventas entre fechas")
    public ResponseEntity<Map<String, BigDecimal>> calculateSales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        BigDecimal total = invoiceService.calculateTotalSales(start, end);
        return ResponseEntity.ok(Map.of(
                "startDate", new BigDecimal(start.toString().replace("-", "")),
                "endDate", new BigDecimal(end.toString().replace("-", "")),
                "totalSales", total
        ));
    }

    /**
     * Crea una nueva factura
     * POST /api/invoices
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    @Operation(summary = "Crear factura", description = "Solo ADMIN o MANAGER. Reduce automáticamente el stock de productos.")
    public ResponseEntity<InvoiceDTO> createInvoice(@Valid @RequestBody InvoiceRequest request) {
        try {
            InvoiceDTO invoice = invoiceService.createInvoice(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(invoice);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Actualiza el estado de una factura
     * PATCH /api/invoices/{id}/status
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    @Operation(summary = "Actualizar estado de factura", description = "Solo ADMIN o MANAGER")
    public ResponseEntity<InvoiceDTO> updateInvoiceStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            Invoice.InvoiceStatus status = Invoice.InvoiceStatus.valueOf(request.get("status"));
            InvoiceDTO invoice = invoiceService.updateInvoiceStatus(id, status);
            return ResponseEntity.ok(invoice);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Marca una factura como pagada
     * PATCH /api/invoices/{id}/mark-paid
     */
    @PatchMapping("/{id}/mark-paid")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    @Operation(summary = "Marcar factura como pagada", description = "Solo ADMIN o MANAGER")
    public ResponseEntity<InvoiceDTO> markAsPaid(@PathVariable Long id) {
        try {
            InvoiceDTO invoice = invoiceService.markAsPaid(id);
            return ResponseEntity.ok(invoice);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Cancela una factura
     * PATCH /api/invoices/{id}/cancel
     */
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Cancelar factura", description = "Solo ADMIN. Devuelve el stock de productos.")
    public ResponseEntity<InvoiceDTO> cancelInvoice(@PathVariable Long id) {
        try {
            InvoiceDTO invoice = invoiceService.cancelInvoice(id);
            return ResponseEntity.ok(invoice);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}