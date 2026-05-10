package br.com.zenon;

import br.com.zenon.enums.Type;
import br.com.zenon.model.Customer;
import br.com.zenon.model.Transaction;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TransactionIngestor {

    public List<Transaction> ingest(String filename) {
        List<Transaction> transactions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            int lineCount = 0;

            // Skip header line
            reader.readLine();

            while ((line = reader.readLine()) != null && lineCount < 100000) {
                try {
                    String[] parts = line.split(",");

                    if (parts.length < 11) {
                        System.err.println("Erro: Linha com poucos campos (esperado 11, encontrado " + parts.length + "): " + line);
                        continue;
                    }

                    int step = Integer.parseInt(parts[0]);
                    Type type = Type.valueOf(parts[1]);
                    BigDecimal amount = new BigDecimal(parts[2]);
                    String nameOrig = parts[3];
                    BigDecimal oldbalanceOrg = new BigDecimal(parts[4]);
                    BigDecimal newbalanceOrig = new BigDecimal(parts[5]);
                    String nameDest = parts[6];
                    BigDecimal oldbalanceDest = new BigDecimal(parts[7]);
                    BigDecimal newbalanceDest = new BigDecimal(parts[8]);
                    boolean isFraud = Integer.parseInt(parts[9]) == 1;
                    boolean isFlaggedFraud = Integer.parseInt(parts[10]) == 1;

                    Customer origin = new Customer(nameOrig, oldbalanceOrg, newbalanceOrig);
                    Customer recipient = new Customer(nameDest, oldbalanceDest, newbalanceDest);

                    Transaction transaction = new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
                    transactions.add(transaction);

                    lineCount++;
                } catch (IllegalArgumentException e) {
                    System.err.println("Erro: " + line + " | " + e.getClass().getName() + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler arquivo: " + e.getMessage());
        }

        return transactions;
    }
}

