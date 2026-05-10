package br.com.zenon.model;

import java.math.BigDecimal;

public record Customer(String name, BigDecimal oldbalance, BigDecimal newbalance) {
    
    public Customer {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("name should not be empty");
        }
        if (oldbalance == null) {
            throw new IllegalArgumentException("oldBalance should not be null");
        }
        if (newbalance == null) {
            throw new IllegalArgumentException("newBalance should not be null");
        }
        if (oldbalance.signum() < 0) {
            throw new IllegalArgumentException("oldBalance should be positive: " + oldbalance);
        }
        if (newbalance.signum() < 0) {
            throw new IllegalArgumentException("newBalance should be positive: " + newbalance);
        }
    }
}
