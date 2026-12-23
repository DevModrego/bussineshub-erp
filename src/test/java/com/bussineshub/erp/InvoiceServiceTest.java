package com.bussineshub.erp;

import com.bussineshub.erp.model.*;
import com.bussineshub.erp.repository.*;
import com.bussineshub.erp.service.InvoiceService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceServiceTest {
    @Test
    void cancellingTwiceRestoresStockOnlyOnce() {
        InvoiceRepository invoices = mock(InvoiceRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        InvoiceService service = new InvoiceService(invoices, mock(CustomerRepository.class),
                products, mock(UserRepository.class));
        Invoice invoice = new Invoice();
        invoice.setCustomer(new Customer());
        invoice.setStatus(Invoice.InvoiceStatus.PENDING);
        Product product = new Product();
        product.setStock(17);
        InvoiceItem item = new InvoiceItem();
        item.setProduct(product);
        item.setQuantity(1);
        item.setUnitPrice(new BigDecimal("10.50"));
        item.calculateSubtotal();
        invoice.addItem(item);
        invoice.calculateTotals();
        assertEquals(new BigDecimal("12.71"), invoice.getTotal());
        when(invoices.findById(1L)).thenReturn(Optional.of(invoice));
        when(invoices.save(invoice)).thenReturn(invoice);
        service.cancelInvoice(1L);
        service.cancelInvoice(1L);
        assertEquals(18, product.getStock());
        verify(products).save(product);
        assertThrows(IllegalArgumentException.class, () -> service.markAsPaid(1L));
    }
}
