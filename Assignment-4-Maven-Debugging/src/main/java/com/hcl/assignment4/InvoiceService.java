package com.hcl.assignment4;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Objects;

/**
 * Core invoice calculation, JSON serialization (via Gson), and diagnostic helpers.
 */
public class InvoiceService {

    private static final Type ITEM_LIST_TYPE = new TypeToken<List<OrderItem>>() {}.getType();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public double calculateSubtotal(List<OrderItem> items) {
        Objects.requireNonNull(items, "Order items must not be null");
        double subtotal = 0.0;
        for (OrderItem item : items) {
            subtotal += item.lineTotal();
        }
        return subtotal;
    }

    /**
     * Legacy method retained to demonstrate the logical defect identified via breakpoints:
     * {@code discountPercent / 100} performs integer division, truncating e.g. 15 / 100 to 0.
     *
     * @deprecated Use {@link #calculateDiscountedTotal(List, int)} instead.
     */
    @Deprecated
    public double calculateDiscountedTotalBuggy(List<OrderItem> items, int discountPercent) {
        validateDiscount(discountPercent);
        double subtotal = calculateSubtotal(items);
        double discountAmount = subtotal * (discountPercent / 100);
        return subtotal - discountAmount;
    }

    /**
     * Corrected calculation using floating-point division ({@code 100.0}) so discounts
     * between 1% and 99% are computed accurately.
     */
    public double calculateDiscountedTotal(List<OrderItem> items, int discountPercent) {
        validateDiscount(discountPercent);
        double subtotal = calculateSubtotal(items);
        double discountAmount = subtotal * (discountPercent / 100.0);
        return subtotal - discountAmount;
    }

    public InvoiceSummary createInvoice(String orderId, String customerName, List<OrderItem> items, int discountPercent) {
        validateDiscount(discountPercent);
        double subtotal = calculateSubtotal(items);
        double finalTotal = calculateDiscountedTotal(items, discountPercent);
        double discountAmount = subtotal - finalTotal;
        String header = formatCustomerHeader(customerName);
        return new InvoiceSummary(orderId, header, items.size(), subtotal, discountPercent, discountAmount, finalTotal);
    }

    /**
     * Formats customer header; intentionally dereferences {@code customerName} directly so a null
     * caller triggers a clear NullPointerException stack trace when invoked without validation.
     */
    public String formatCustomerHeader(String customerName) {
        String normalized = customerName.trim();
        return "CUSTOMER: " + normalized.toUpperCase();
    }

    public String toJson(InvoiceSummary summary) {
        return gson.toJson(summary);
    }

    public InvoiceSummary fromJson(String json) {
        return gson.fromJson(json, InvoiceSummary.class);
    }

    public List<OrderItem> parseOrderItems(String jsonArray) {
        return gson.fromJson(jsonArray, ITEM_LIST_TYPE);
    }

    private static void validateDiscount(int discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount percent must be between 0 and 100: " + discountPercent);
        }
    }
}
