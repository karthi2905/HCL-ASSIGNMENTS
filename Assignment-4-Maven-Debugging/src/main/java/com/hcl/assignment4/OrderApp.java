package com.hcl.assignment4;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

/**
 * Main entry point demonstrating Maven packaging, Gson JSON export,
 * the before/after logical defect fix, and stack trace inspection.
 */
public class OrderApp {

    public static void main(String[] args) {
        InvoiceService service = new InvoiceService();

        String rawItemsJson = """
                [
                  {"sku": "LAP-101", "name": "Laptop Stand", "quantity": 2, "unitPrice": 500.0},
                  {"sku": "KEY-202", "name": "Mechanical Keyboard", "quantity": 1, "unitPrice": 1000.0}
                ]
                """;

        List<OrderItem> items = service.parseOrderItems(rawItemsJson);
        int discountPercent = 15;

        double buggyTotal = service.calculateDiscountedTotalBuggy(items, discountPercent);
        double fixedTotal = service.calculateDiscountedTotal(items, discountPercent);

        InvoiceSummary invoice = service.createInvoice("ORD-4001", "Aarav Sharma", items, discountPercent);

        System.out.println("=== Assignment 4: Order Invoice App (Maven + Gson + Debugging) ===");
        System.out.printf("Subtotal                    : %.2f%n", invoice.getSubtotal());
        System.out.printf("Buggy Total (15%% off)       : %.2f  <-- integer division (15 / 100 == 0)%n", buggyTotal);
        System.out.printf("Corrected Total (15%% off)   : %.2f  <-- floating-point (15 / 100.0 == 0.15)%n", fixedTotal);

        System.out.println("\n=== Gson JSON Invoice Export ===");
        System.out.println(service.toJson(invoice));

        System.out.println("=== Reproduced Stack Trace Sample (Null Customer Input) ===");
        try {
            service.createInvoice("ORD-4002", null, items, discountPercent);
        } catch (RuntimeException ex) {
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            System.out.println(sw.toString().trim());
        }
    }
}
