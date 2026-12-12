package com.acme.catchup.platform.practice.shared.domain.model.valueobjects;

import java.math.BigDecimal;
import java.util.Objects;

public record StorageCapacity(BigDecimal amount, StorageUnit unit) {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");

    public StorageCapacity {
        if (amount == null) {
            throw new IllegalArgumentException("Capacity amount must not be null");
        }
        if (unit == null) {
            throw new IllegalArgumentException("Capacity unit must not be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Capacity amount must be non-negative");
        }
        BigDecimal normalized = amount.stripTrailingZeros();
        if (normalized.scale() > 2) {
            throw new IllegalArgumentException("Capacity amount must have at most 2 decimal places");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("Capacity amount exceeds DECIMAL(15,2) limit");
        }
    }

    public boolean isPositive() {
        return this.amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public StorageCapacity subtract(StorageCapacity other) {
        if (other == null) {
            throw new IllegalArgumentException("Capacity to subtract must not be null");
        }
        if (this.unit != other.unit) {
            throw new IllegalArgumentException("Cannot subtract capacities with different units");
        }
        BigDecimal remaining = this.amount.subtract(other.amount);
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Resulting capacity cannot be negative");
        }
        return new StorageCapacity(remaining, this.unit);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StorageCapacity that)) return false;
        return this.unit == that.unit && this.amount.compareTo(that.amount) == 0;
    }

    @Override
    public int hashCode() {
        BigDecimal normalized = this.amount.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : this.amount.stripTrailingZeros();
        return Objects.hash(normalized, this.unit);
    }
}
