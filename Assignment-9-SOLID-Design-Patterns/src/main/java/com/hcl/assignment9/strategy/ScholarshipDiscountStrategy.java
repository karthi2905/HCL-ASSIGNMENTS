package com.hcl.assignment9.strategy;

/**
 * Merit scholarship discount algorithm (25% off).
 */
public class ScholarshipDiscountStrategy implements DiscountStrategy {

    private static final double RATE = 0.25;

    @Override
    public String name() {
        return "Scholarship (25% off)";
    }

    @Override
    public double applyDiscount(double baseFee) {
        return baseFee * (1.0 - RATE);
    }
}
