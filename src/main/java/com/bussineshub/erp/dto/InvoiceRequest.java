package com.bussineshub.erp.dto;

import com.bussineshub.erp.model.Invoice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO para crear/actualizar factura
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceRequest {

    @NotNull(message = "El ID del cliente es obligatorio")
    private Long customerId;

    @NotNull(message = "La fecha de emisión es obligatoria")
    private LocalDate issueDate;

    private LocalDate dueDate;

    private Invoice.InvoiceStatus status = Invoice.InvoiceStatus.PENDING;

    @NotEmpty(message = "La factura debe tener al menos un producto")
    @Valid
    private List<InvoiceItemRequest> items;

    private BigDecimal discount = BigDecimal.ZERO;

    private String notes;
}