package com.hcl.assignment9.patterns;

import com.hcl.assignment9.strategy.DiscountStrategy;
import com.hcl.assignment9.strategy.EarlyBirdDiscountStrategy;
import com.hcl.assignment9.strategy.RegularDiscountStrategy;
import com.hcl.assignment9.strategy.ScholarshipDiscountStrategy;

/**
 * FACTORY PATTERN use case:
 * Centralizes DiscountStrategy creation from a runtime tier string (e.g., API/config input)
 * so callers don't scatter if/switch object instantiation across the codebase.
 */
public final class DiscountStrategyFactory {

    private DiscountStrategyFactory() {
    }

    public static DiscountStrategy create(String tier) {
        if (tier == null) {
            return new RegularDiscountStrategy();
        }
        return switch (tier.trim().toUpperCase()) {
            case "SCHOLARSHIP" -> new ScholarshipDiscountStrategy();
            case "EARLY_BIRD" -> new EarlyBirdDiscountStrategy();
            case "REGULAR" -> new RegularDiscountStrategy();
            default -> throw new IllegalArgumentException("Unknown discount tier: " + tier);
        };
    }
}
