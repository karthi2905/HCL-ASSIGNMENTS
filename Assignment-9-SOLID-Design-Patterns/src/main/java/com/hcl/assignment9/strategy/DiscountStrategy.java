package com.hcl.assignment9.strategy;

/**
 * Strategy interface for interchangeable tuition-fee discount algorithms.
 * Allows adding new discount policies without modifying TuitionFeeService (OCP).
 */
public interface DiscountStrategy {
    String name();
    double applyDiscount(double baseFee);
}
