package com.hcl.assignment4;

/**
 * Computed invoice payload serialized to JSON using Gson.
 */
public class InvoiceSummary {

    private String orderId;
    private String customerHeader;
    private int itemCount;
    private double subtotal;
    private int discountPercent;
    private double discountAmount;
    private double finalTotal;

    public InvoiceSummary() {
        // Required by Gson for deserialization
    }

    public InvoiceSummary(
            String orderId,
            String customerHeader,
            int itemCount,
            double subtotal,
            int discountPercent,
            double discountAmount,
            double finalTotal
    ) {
        this.orderId = orderId;
        this.customerHeader = customerHeader;
        this.itemCount = itemCount;
        this.subtotal = subtotal;
        this.discountPercent = discountPercent;
        this.discountAmount = discountAmount;
        this.finalTotal = finalTotal;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerHeader() {
        return customerHeader;
    }

    public int getItemCount() {
        return itemCount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getFinalTotal() {
        return finalTotal;
    }
}
