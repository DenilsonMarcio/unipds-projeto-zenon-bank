package br.com.zenon.model;

import br.com.zenon.enums.Type;

import java.math.BigDecimal;

public record Transaction(int step, Type type, BigDecimal amount, Customer origin, Customer recipient, boolean isFraud, boolean isFlaggedFraud) {

}