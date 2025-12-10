package com.bussineshub.erp.controller;

import com.bussineshub.erp.dto.CustomerDTO;
import com.bussineshub.erp.dto.CustomerRequest;
import com.bussineshub.erp.model.Customer;
import com.bussineshub.erp.service.CustomerService;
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

/**
 * Controller para gestión de clientes
 */
@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Gestión de clientes")
@SecurityRequirement(name = "bearerAuth")
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Obtiene todos los clientes
     * GET /api/customers
     */
    @GetMapping
    @Operation(summary = "Listar todos los clientes")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    /**
     * Obtiene solo clientes activos
     * GET /api/customers/active
     */
    @GetMapping("/active")
    @Operation(summary = "Listar clientes activos")
    public ResponseEntity<List<CustomerDTO>> getActiveCustomers() {
        return ResponseEntity.ok(customerService.getAllActiveCustomers());
    }

    /**
     * Obtiene un cliente por ID
     * GET /api/customers/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener cliente por ID")
    public ResponseEntity<CustomerDTO> getCustomerById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(customerService.getCustomerById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtiene un cliente por documento
     * GET /api/customers/document/{documentNumber}
     */
    @GetMapping("/document/{documentNumber}")
    @Operation(summary = "Obtener cliente por número de documento")
    public ResponseEntity<CustomerDTO> getCustomerByDocument(@PathVariable String documentNumber) {
        try {
            return ResponseEntity.ok(customerService.getCustomerByDocument(documentNumber));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Busca clientes por nombre
     * GET /api/customers/search?name=xxx
     */
    @GetMapping("/search")
    @Operation(summary = "Buscar clientes por nombre")
    public ResponseEntity<List<CustomerDTO>> searchCustomers(@RequestParam String name) {
        return ResponseEntity.ok(customerService.searchCustomersByName(name));
    }

    /**
     * Obtiene clientes por tipo
     * GET /api/customers/type/{type}
     */
    @GetMapping("/type/{type}")
    @Operation(summary = "Listar clientes por tipo (INDIVIDUAL/BUSINESS)")
    public ResponseEntity<List<CustomerDTO>> getCustomersByType(@PathVariable Customer.CustomerType type) {
        return ResponseEntity.ok(customerService.getCustomersByType(type));
    }

    /**
     * Obtiene clientes por ciudad
     * GET /api/customers/city/{city}
     */
    @GetMapping("/city/{city}")
    @Operation(summary = "Listar clientes por ciudad")
    public ResponseEntity<List<CustomerDTO>> getCustomersByCity(@PathVariable String city) {
        return ResponseEntity.ok(customerService.getCustomersByCity(city));
    }

    /**
     * Obtiene todas las ciudades
     * GET /api/customers/cities
     */
    @GetMapping("/cities")
    @Operation(summary = "Listar todas las ciudades")
    public ResponseEntity<List<String>> getAllCities() {
        return ResponseEntity.ok(customerService.getAllCities());
    }

    /**
     * Obtiene estadísticas de clientes
     * GET /api/customers/stats
     */
    @GetMapping("/stats")
    @Operation(summary = "Obtener estadísticas de clientes")
    public ResponseEntity<Object> getCustomerStats() {
        return ResponseEntity.ok(new Object() {
            public final long totalActive = customerService.countActiveCustomers();
            public final long individuals = customerService.countCustomersByType(Customer.CustomerType.INDIVIDUAL);
            public final long businesses = customerService.countCustomersByType(Customer.CustomerType.BUSINESS);
        });
    }

    /**
     * Crea un nuevo cliente
     * POST /api/customers
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    @Operation(summary = "Crear cliente", description = "Solo ADMIN o MANAGER")
    public ResponseEntity<CustomerDTO> createCustomer(@Valid @RequestBody CustomerRequest request) {
        try {
            CustomerDTO customer = customerService.createCustomer(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(customer);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Actualiza un cliente existente
     * PUT /api/customers/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MANAGER')")
    @Operation(summary = "Actualizar cliente", description = "Solo ADMIN o MANAGER")
    public ResponseEntity<CustomerDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request) {
        try {
            CustomerDTO customer = customerService.updateCustomer(id, request);
            return ResponseEntity.ok(customer);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Desactiva un cliente (soft delete)
     * DELETE /api/customers/{id}/deactivate
     */
    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Desactivar cliente", description = "Solo ADMIN")
    public ResponseEntity<Void> deactivateCustomer(@PathVariable Long id) {
        try {
            customerService.deactivateCustomer(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Elimina un cliente permanentemente
     * DELETE /api/customers/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Eliminar cliente permanentemente", description = "Solo ADMIN")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        try {
            customerService.deleteCustomer(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}