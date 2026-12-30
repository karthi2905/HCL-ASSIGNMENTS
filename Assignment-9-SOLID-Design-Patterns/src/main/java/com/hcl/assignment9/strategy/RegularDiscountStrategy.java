package com.hcl.assignment9.strategy;

/**
 * Standard tuition fee with no discount (0% off).
 */
public class RegularDiscountStrategy implements DiscountStrategy {

    @Override
    public String name() {
        return "Regular (0% off)";
    }

    @Override
    public double applyDiscount(double baseFee) {
        return baseFee;
    }
}
