package com.bussineshub.erp.service;

import com.bussineshub.erp.dto.InvoiceDTO;
import com.bussineshub.erp.dto.InvoiceItemDTO;
import com.bussineshub.erp.dto.InvoiceItemRequest;
import com.bussineshub.erp.dto.InvoiceRequest;
import com.bussineshub.erp.model.Customer;
import com.bussineshub.erp.model.Invoice;
import com.bussineshub.erp.model.InvoiceItem;
import com.bussineshub.erp.model.Product;
import com.bussineshub.erp.model.User;
import com.bussineshub.erp.repository.CustomerRepository;
import com.bussineshub.erp.repository.InvoiceRepository;
import com.bussineshub.erp.repository.ProductRepository;
import com.bussineshub.erp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de lógica de negocio para Facturas
 */
@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * Crea una nueva factura
     */
    public InvoiceDTO createInvoice(InvoiceRequest request) {
        log.info("Creando nueva factura para cliente ID: {}", request.getCustomerId());

        // Validar y obtener el cliente
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id: " + request.getCustomerId()));

        // Crear la factura
        if (!Boolean.TRUE.equals(customer.getActive()) ||
                request.getStatus() == null || request.getStatus() == Invoice.InvoiceStatus.CANCELLED ||
                request.getDiscount() == null || request.getDiscount().signum() < 0 ||
                (request.getDueDate() != null && request.getDueDate().isBefore(request.getIssueDate()))) {
            throw new IllegalArgumentException("Datos de factura no válidos");
        }
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setCustomer(customer);
        invoice.setIssueDate(request.getIssueDate());
        invoice.setDueDate(request.getDueDate() != null ? request.getDueDate() : request.getIssueDate().plusDays(30));
        invoice.setStatus(request.getStatus());
        invoice.setDiscount(request.getDiscount());
        invoice.setNotes(request.getNotes());

        // Obtener el usuario actual
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        userRepository.findByUsername(username).ifPresent(invoice::setCreatedBy);

        // Procesar los items
        for (InvoiceItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + itemRequest.getProductId()));

            // Verificar stock disponible
            if (!Boolean.TRUE.equals(product.getActive())) throw new IllegalArgumentException("Producto inactivo");
            if (product.getStock() < itemRequest.getQuantity()) {
                throw new RuntimeException("Stock insuficiente para el producto: " + product.getName() +
                        ". Disponible: " + product.getStock() + ", Solicitado: " + itemRequest.getQuantity());
            }

            // Crear el item de factura usando el método helper de Invoice
            invoice.addItem(createInvoiceItem(invoice, product, itemRequest.getQuantity()));

            // Reducir el stock del producto
            product.setStock(product.getStock() - itemRequest.getQuantity());
            productRepository.save(product);
        }

        // Calcular totales
        invoice.calculateTotals();
        if (invoice.getTotal().signum() < 0) throw new IllegalArgumentException("Descuento excesivo");

        invoice = invoiceRepository.save(invoice);
        log.info("Factura creada exitosamente: {}", invoice.getInvoiceNumber());

        return convertToDTO(invoice);
    }

    /**
     * Obtiene una factura por ID
     */
    @Transactional(readOnly = true)
    public InvoiceDTO getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada con id: " + id));
        return convertToDTO(invoice);
    }

    /**
     * Obtiene una factura por número
     */
    @Transactional(readOnly = true)
    public InvoiceDTO getInvoiceByNumber(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada con número: " + invoiceNumber));
        return convertToDTO(invoice);
    }

    /**
     * Lista todas las facturas
     */
    @Transactional(readOnly = true)
    public List<InvoiceDTO> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Lista facturas por cliente
     */
    @Transactional(readOnly = true)
    public List<InvoiceDTO> getInvoicesByCustomer(Long customerId) {
        return invoiceRepository.findByCustomerId(customerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Lista facturas por estado
     */
    @Transactional(readOnly = true)
    public List<InvoiceDTO> getInvoicesByStatus(Invoice.InvoiceStatus status) {
        return invoiceRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Lista facturas entre fechas
     */
    @Transactional(readOnly = true)
    public List<InvoiceDTO> getInvoicesBetweenDates(LocalDate startDate, LocalDate endDate) {
        return invoiceRepository.findByIssueDateBetween(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene facturas vencidas
     */
    @Transactional(readOnly = true)
    public List<InvoiceDTO> getOverdueInvoices() {
        return invoiceRepository.findOverdueInvoices().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Actualiza el estado de una factura
     */
    public InvoiceDTO updateInvoiceStatus(Long id, Invoice.InvoiceStatus status) {
        log.info("Actualizando estado de factura ID {} a {}", id, status);
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada con id: " + id));

        if (status == Invoice.InvoiceStatus.CANCELLED || invoice.getStatus() == Invoice.InvoiceStatus.CANCELLED) {
            throw new IllegalArgumentException("Para anular usa /cancel. Una anulación es definitiva");
        }
        invoice.setStatus(status);
        invoice = invoiceRepository.save(invoice);
        log.info("Estado actualizado exitosamente");

        return convertToDTO(invoice);
    }

    /**
     * Marca una factura como pagada
     */
    public InvoiceDTO markAsPaid(Long id) {
        return updateInvoiceStatus(id, Invoice.InvoiceStatus.PAID);
    }

    /**
     * Cancela una factura
     */
    public InvoiceDTO cancelInvoice(Long id) {
        log.info("Cancelando factura ID: {}", id);
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada con id: " + id));

        // Devolver el stock de los productos
        if (invoice.getStatus() == Invoice.InvoiceStatus.CANCELLED) return convertToDTO(invoice);
        invoice.getItems().forEach(item -> {
            Product product = item.getProduct();
            product.setStock(Math.addExact(product.getStock(), item.getQuantity()));
            productRepository.save(product);
        });

        invoice.setStatus(Invoice.InvoiceStatus.CANCELLED);
        invoice = invoiceRepository.save(invoice);
        log.info("Factura cancelada exitosamente");

        return convertToDTO(invoice);
    }

    /**
     * Calcula el total de ventas entre fechas
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalSales(LocalDate startDate, LocalDate endDate) {
        return invoiceRepository.calculateTotalSalesBetweenDates(startDate, endDate);
    }

    /**
     * Genera un número de factura único
     */
    private String generateInvoiceNumber() {
        String year = String.valueOf(Year.now().getValue());
        String pattern = "FAC-" + year + "-%";

        List<String> lastNumbers = invoiceRepository.findLastInvoiceNumberByPattern(pattern);

        int nextNumber = lastNumbers.stream()
                .mapToInt(number -> Integer.parseInt(number.substring(number.lastIndexOf('-') + 1)))
                .max().orElse(0) + 1;
        return String.format("FAC-%s-%04d", year, nextNumber);
    }

    /**
     * Crea un InvoiceItem (método helper)
     */
    private InvoiceItem createInvoiceItem(Invoice invoice, Product product, Integer quantity) {
        InvoiceItem item = new InvoiceItem();
        item.setInvoice(invoice);
        item.setProduct(product);
        item.setProductName(product.getName());
        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());
        item.calculateSubtotal();
        return item;
    }

    /**
     * Convierte una entidad Invoice a DTO
     */
    private InvoiceDTO convertToDTO(Invoice invoice) {
        InvoiceDTO dto = new InvoiceDTO();
        dto.setId(invoice.getId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setCustomerId(invoice.getCustomer().getId());
        dto.setCustomerName(invoice.getCustomer().getName());
        dto.setIssueDate(invoice.getIssueDate());
        dto.setDueDate(invoice.getDueDate());
        dto.setStatus(invoice.getStatus());
        dto.setSubtotal(invoice.getSubtotal());
        dto.setTaxAmount(invoice.getTaxAmount());
        dto.setDiscount(invoice.getDiscount());
        dto.setTotal(invoice.getTotal());
        dto.setNotes(invoice.getNotes());
        dto.setCreatedAt(invoice.getCreatedAt());
        dto.setUpdatedAt(invoice.getUpdatedAt());

        if (invoice.getCreatedBy() != null) {
            dto.setCreatedByUsername(invoice.getCreatedBy().getUsername());
        }

        // Convertir items
        List<InvoiceItemDTO> itemDTOs = invoice.getItems().stream()
                .map(item -> {
                    InvoiceItemDTO itemDTO = new InvoiceItemDTO();
                    itemDTO.setId(item.getId());
                    itemDTO.setProductId(item.getProduct().getId());
                    itemDTO.setProductName(item.getProductName());
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setUnitPrice(item.getUnitPrice());
                    itemDTO.setSubtotal(item.getSubtotal());
                    return itemDTO;
                })
                .collect(Collectors.toList());

        dto.setItems(itemDTOs);

        return dto;
    }
}
