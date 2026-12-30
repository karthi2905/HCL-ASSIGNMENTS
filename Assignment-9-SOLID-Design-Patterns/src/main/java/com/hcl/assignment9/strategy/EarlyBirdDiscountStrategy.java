package com.hcl.assignment9.strategy;

/**
 * Early-bird enrollment discount algorithm (10% off).
 */
public class EarlyBirdDiscountStrategy implements DiscountStrategy {

    private static final double RATE = 0.10;

    @Override
    public String name() {
        return "EarlyBird (10% off)";
    }

    @Override
    public double applyDiscount(double baseFee) {
        return baseFee * (1.0 - RATE);
    }
}
