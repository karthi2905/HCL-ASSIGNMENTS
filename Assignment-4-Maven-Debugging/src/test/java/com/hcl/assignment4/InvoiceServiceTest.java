package com.hcl.assignment4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvoiceServiceTest {

    private InvoiceService service;
    private List<OrderItem> sampleItems;

    @BeforeEach
    void setUp() {
        service = new InvoiceService();
        sampleItems = List.of(
                new OrderItem("LAP-101", "Laptop Stand", 2, 500.0),
                new OrderItem("KEY-202", "Mechanical Keyboard", 1, 1000.0)
        );
    }

    @Test
    void calculatesSubtotalAccurately() {
        assertEquals(2000.0, service.calculateSubtotal(sampleItems), 0.001);
    }

    @Test
    void demonstratesLogicalDefectInBuggyDiscountMethod() {
        // 15 / 100 evaluates to integer 0, leaving subtotal unchanged
        assertEquals(2000.0, service.calculateDiscountedTotalBuggy(sampleItems, 15), 0.001);
    }

    @Test
    void appliesPercentageDiscountAccuratelyAfterFix() {
        assertEquals(1700.0, service.calculateDiscountedTotal(sampleItems, 15), 0.001);
        assertEquals(2000.0, service.calculateDiscountedTotal(sampleItems, 0), 0.001);
        assertEquals(0.0, service.calculateDiscountedTotal(sampleItems, 100), 0.001);
    }

    @Test
    void serializesAndDeserializesInvoiceWithGson() {
        InvoiceSummary summary = service.createInvoice("ORD-4001", "Aarav Sharma", sampleItems, 15);
        String json = service.toJson(summary);

        assertTrue(json.contains("\"orderId\": \"ORD-4001\""));
        assertTrue(json.contains("\"discountAmount\": 300.0"));

        InvoiceSummary parsed = service.fromJson(json);
        assertNotNull(parsed);
        assertEquals("CUSTOMER: AARAV SHARMA", parsed.getCustomerHeader());
        assertEquals(1700.0, parsed.getFinalTotal(), 0.001);
    }

    @Test
    void parsesOrderItemsArrayFromJsonWithGson() {
        String json = "[{\"sku\":\"MOU-303\",\"name\":\"Wireless Mouse\",\"quantity\":3,\"unitPrice\":250.0}]";
        List<OrderItem> parsed = service.parseOrderItems(json);

        assertEquals(1, parsed.size());
        assertEquals(750.0, service.calculateSubtotal(parsed), 0.001);
    }

    @Test
    void rejectsOutOfRangeDiscountAndNullCustomerThrowsNullPointer() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateDiscountedTotal(sampleItems, -5));
        assertThrows(IllegalArgumentException.class, () -> service.calculateDiscountedTotal(sampleItems, 110));
        assertThrows(NullPointerException.class, () -> service.createInvoice("ORD-4002", null, sampleItems, 10));
    }
}
