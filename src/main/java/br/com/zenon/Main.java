package br.com.zenon;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import java.math.BigDecimal;
import br.com.zenon.model.Transaction;
import br.com.zenon.enums.Type;
import br.com.zenon.repository.TransactionRepository;
import br.com.zenon.repository.TransactionListRepository;
import br.com.zenon.repository.TransactionMapRepository;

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

        // ====== DEMONSTRAÇÃO: List O(n) vs Map O(1) ======
        IO.println("\n\n=== BENCHMARK: List O(n) vs Map O(1) ===\n");

        // Teste 1: Busca com valores existentes
        testTransactionSearch(transactions, "C1231006815", "Existente");

        // Teste 2: Busca com valores não existentes
        testTransactionSearch(transactions, "C12345", "Não Existente");

        // Teste 3: Pior caso - última transação da lista
        if (!transactions.isEmpty()) {
            String lastOrigin = transactions.getLast().origin().name();
            IO.println("\n[PIOR CASO] Buscando última transação da lista: " + lastOrigin);
            compareRepositoryPerformance(transactions, lastOrigin);
        }
    }

    private void testTransactionSearch(List<Transaction> transactions, String originName, String testType) {
        IO.println("\n--- Teste de Cliente " + testType + ": " + originName + " ---");

        TransactionRepository listRepo = new TransactionListRepository(transactions);
        Optional<Transaction> result = listRepo.findByOriginName(originName);

        if (result.isPresent()) {
            IO.println("Transação encontrada: " + result.get());
        } else {
            IO.println("Transação não encontrada para o cliente " + originName);
        }
    }

    private void compareRepositoryPerformance(List<Transaction> transactions, String originName) {
        // Teste com List Repository (O(n))
        TransactionRepository listRepo = new TransactionListRepository(transactions);

        long startList = System.nanoTime();
        Optional<Transaction> resultList = listRepo.findByOriginName(originName);
        long endList = System.nanoTime();
        long timeList = endList - startList;

        // Teste com Map Repository (O(1))
        TransactionRepository mapRepo = new TransactionMapRepository(transactions);

        long startMap = System.nanoTime();
        Optional<Transaction> resultMap = mapRepo.findByOriginName(originName);
        long endMap = System.nanoTime();
        long timeMap = endMap - startMap;

        IO.println("\n📊 Resultados do Benchmark:");
        IO.println("TransactionListRepository (O(n)):");
        IO.println("  - Tempo de busca: " + timeList + " nanosegundos");
        if (resultList.isPresent()) {
            IO.println("  - Resultado: " + resultList.get());
        }

        IO.println("\nTransactionMapRepository (O(1)):");
        IO.println("  - Tempo de busca: " + timeMap + " nanosegundos");
        if (resultMap.isPresent()) {
            IO.println("  - Resultado: " + resultMap.get());
        }

        long ratio = timeList / Math.max(timeMap, 1);
        IO.println("\n⚡ Análise de Performance:");
        IO.println("  - List foi " + ratio + "x mais lenta que Map");
        IO.println("  - Overhead do Map: " + timeMap + " ns");
        IO.println("  - Diferença: " + (timeList - timeMap) + " ns");
        IO.println("\n💡 Conclusão: O Map (O(1)) é significativamente mais eficiente!");
    }
}
