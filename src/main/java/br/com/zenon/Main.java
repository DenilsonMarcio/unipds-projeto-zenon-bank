package br.com.zenon;

import br.com.zenon.enums.Type;
import br.com.zenon.model.Customer;
import br.com.zenon.model.Transaction;

import java.math.BigDecimal;

public class Main {

    void main() {
        var transaction_1 = new Transaction(
                1, Type.PAYMENT, new BigDecimal("9839.64"),
                    new Customer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                    new Customer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                Boolean.FALSE, Boolean.FALSE);

        var transaction_2 = new Transaction(
                743, Type.CASH_OUT, new BigDecimal("850002.52"),
                new Customer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new Customer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                Boolean.TRUE, Boolean.FALSE);

        IO.println(transaction_1);;
        IO.println(transaction_2);

    }
}
