package com.bussineshub.erp;

import com.bussineshub.erp.model.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {
    @Test void stockAtMinimumTriggersWarning() {
        Product p = new Product();
        p.setMinStock(4);
        p.setStock(5);
        assertFalse(p.isLowStock());
        p.setStock(4);
        assertTrue(p.isLowStock());
    }

    @Test void invoiceIncludesTaxAndRecalculatesAfterRemoval() {
        Invoice invoice = new Invoice();
        invoice.setDiscount(BigDecimal.ZERO);
        InvoiceItem item = new InvoiceItem();
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("12.00"));
        invoice.addItem(item);
        assertEquals(0, new BigDecimal("29.04").compareTo(invoice.getTotal()));
        invoice.removeItem(item);
        assertEquals(0, BigDecimal.ZERO.compareTo(invoice.getTotal()));
    }
}
