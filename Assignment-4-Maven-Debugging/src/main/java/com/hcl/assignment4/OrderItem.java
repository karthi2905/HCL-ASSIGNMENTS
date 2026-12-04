package com.hcl.assignment4;

/**
 * Line item in a customer order.
 */
public class OrderItem {

    private String sku;
    private String name;
    private int quantity;
    private double unitPrice;

    public OrderItem() {
        // Required by Gson for deserialization
    }

    public OrderItem(String sku, String name, int quantity, double unitPrice) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative: " + unitPrice);
        }
        this.sku = sku;
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double lineTotal() {
        return quantity * unitPrice;
    }
}
