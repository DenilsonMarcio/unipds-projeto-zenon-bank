package br.com.zenon;

import java.util.List;
import br.com.zenon.model.Transaction;

public class Main {

    void main() {
        String csvFilePath = "src/main/resources/data/paysim_with_bad_data.csv";

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(csvFilePath);

        IO.println(transactions.size());

        for (Transaction transaction : transactions) {
            IO.println(transaction);
        }
    }
}
