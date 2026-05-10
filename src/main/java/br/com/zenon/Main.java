package br.com.zenon;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.math.BigDecimal;
import br.com.zenon.model.Transaction;
import br.com.zenon.enums.Type;

public class Main {

    void main() {
        String csvFilePath = "src/main/resources/data/PS_20174392719_1491204439457_log.csv";

        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(csvFilePath);

        FraudAnalyzer analyzer = new FraudAnalyzer(transactions);

        long fraudCount = analyzer.countFrauds();
        IO.println("1. Total de Fraudes: " + fraudCount);

        IO.println("2. Top 3 Fraudes de Maior Valor:");
        int limit = 3;
        List<BigDecimal> topFrauds = analyzer.getTopFraudAmounts(limit);
        for (BigDecimal amount : topFrauds) {
            IO.println(String.format("%.2f", amount));
        }

        IO.println("3. Clientes Suspeitos:");
        Set<String> suspiciousClients = analyzer.getTop5SuspiciousClients();
        for (String client : suspiciousClients) {
            IO.println(client);
        }

        BigDecimal totalLoss = analyzer.calculateTotalFraudLoss();
        IO.println("4. Prejuízo Total: " + String.format("%.2f", totalLoss));

        IO.println("5. Fraudes por Tipo:");
        Map<Type, Long> fraudsByType = analyzer.countFraudsByType();
        fraudsByType.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .forEach(entry -> IO.println(" - " + entry.getKey() + ": " + entry.getValue()));
    }
}
