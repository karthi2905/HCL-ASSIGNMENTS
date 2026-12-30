package com.hcl.assignment9.strategy;

import java.util.Objects;

/**
 * High-level billing service depending solely on the DiscountStrategy abstraction
 * via constructor injection (DIP + Strategy Pattern).
 */
public class TuitionFeeService {

    private final DiscountStrategy discountStrategy;

    public TuitionFeeService(DiscountStrategy discountStrategy) {
        this.discountStrategy = Objects.requireNonNull(discountStrategy, "discountStrategy must not be null");
    }

    public double calculateFinalFee(double baseFee) {
        if (baseFee < 0) {
            throw new IllegalArgumentException("Base fee cannot be negative: " + baseFee);
        }
        return discountStrategy.applyDiscount(baseFee);
    }

    public String activePolicy() {
        return discountStrategy.name();
    }
}
