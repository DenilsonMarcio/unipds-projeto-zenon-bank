package br.com.zenon;

import java.util.List;
import br.com.zenon.model.Transaction;

public class Main {

    void main() {
        String csvFilePath = "src/main/resources/data/PS_20174392719_1491204439457_log.csv";

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(csvFilePath);

        IO.println("Total de transações carregadas: " + transactions.size());
        IO.println("\nPrimeiras 10 transações:");

        for (int i = 0; i < Math.min(10, transactions.size()); i++) {
            IO.println((i + 1) + ". " + transactions.get(i));
        }
    }
}
