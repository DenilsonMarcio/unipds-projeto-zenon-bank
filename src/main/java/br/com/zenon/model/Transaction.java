package br.com.zenon.model;

import br.com.zenon.enums.Type;

import java.math.BigDecimal;

public record Transaction(int step, Type type, BigDecimal amount, Customer customerOrig, Customer customerDest, boolean isFraud, boolean isFlaggedFraud) {

}