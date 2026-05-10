package br.com.zenon.model;

import br.com.zenon.enums.Type;

import java.math.BigDecimal;

public record Transaction(int step, Type type, BigDecimal amount, Customer origin, Customer recipient, boolean isFraud, boolean isFlaggedFraud) {
    
    public Transaction {
        if (step < 1) {
            throw new IllegalArgumentException("step should be positive: " + step);
        }
        if (type == null) {
            throw new IllegalArgumentException("type should not be null");
        }
        if (amount == null) {
            throw new IllegalArgumentException("amount should not be null");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount should be positive: " + amount);
        }
        if (origin == null) {
            throw new IllegalArgumentException("origin should not be null");
        }
        if (recipient == null) {
            throw new IllegalArgumentException("recipient should not be null");
        }
    }
}