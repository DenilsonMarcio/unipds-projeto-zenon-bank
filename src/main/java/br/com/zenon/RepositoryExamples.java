package br.com.zenon;

import br.com.zenon.model.Transaction;
import br.com.zenon.repository.TransactionRepository;
import br.com.zenon.repository.TransactionListRepository;
import br.com.zenon.repository.TransactionMapRepository;

import java.util.List;
import java.util.Optional;

/**
 * Exemplos de como utilizar os repositórios de transações
 * com diferentes implementações (List O(n) vs Map O(1))
 */
public class RepositoryExamples {

    void main() {
        // ========== PASSO 1: CARREGAR DADOS ==========
        String csvFilePath = "src/main/resources/data/PS_20174392719_1491204439457_log.csv";
        TransactionIngestor ingestor = new TransactionIngestor();
        List<Transaction> transactions = ingestor.ingest(csvFilePath);

        System.out.println("✅ Carregadas " + transactions.size() + " transações\n");

        // ========== PASSO 2: USAR INTERFACE COM LIST (O(n)) ==========
        System.out.println("=== Exemplo 1: Usando List (O(n)) ===");
        example1ListRepository(transactions);

        // ========== PASSO 3: USAR INTERFACE COM MAP (O(1)) ==========
        System.out.println("\n=== Exemplo 2: Usando Map (O(1)) ===");
        example2MapRepository(transactions);

        // ========== PASSO 4: TROCAR IMPLEMENTAÇÃO FACILMENTE ==========
        System.out.println("\n=== Exemplo 3: Trocar Implementação Dinamicamente ===");
        example3DynamicSwitch(transactions);

        // ========== PASSO 5: BENCHMARK COMPARATIVO ==========
        System.out.println("\n=== Exemplo 4: Benchmark Completo ===");
        example4Benchmark(transactions);
    }

    /**
     * Exemplo 1: Usando a implementação com List
     */
    private static void example1ListRepository(List<Transaction> transactions) {
        // Criar repositório com List
        TransactionRepository repository = new TransactionListRepository(transactions);

        // Casos de teste
        String[] testClients = {"C1231006815", "C12345", "C1868032458"};

        for (String clientName : testClients) {
            Optional<Transaction> result = repository.findByOriginName(clientName);

            if (result.isPresent()) {
                System.out.println("✅ Encontrado: " + clientName);
                System.out.println("   Tipo: " + result.get().type());
                System.out.println("   Valor: " + result.get().amount());
            } else {
                System.out.println("❌ Não encontrado: " + clientName);
            }
        }
    }

    /**
     * Exemplo 2: Usando a implementação com Map
     */
    private static void example2MapRepository(List<Transaction> transactions) {
        // Criar repositório com Map
        TransactionRepository repository = new TransactionMapRepository(transactions);

        // Mesmos casos de teste
        String[] testClients = {"C1231006815", "C12345", "C1868032458"};

        for (String clientName : testClients) {
            Optional<Transaction> result = repository.findByOriginName(clientName);

            if (result.isPresent()) {
                System.out.println("✅ Encontrado: " + clientName);
                System.out.println("   Tipo: " + result.get().type());
                System.out.println("   Valor: " + result.get().amount());
            } else {
                System.out.println("❌ Não encontrado: " + clientName);
            }
        }
    }

    /**
     * Exemplo 3: Trocar de implementação através da interface
     * Demonstra a vantagem do Strategy Pattern
     */
    private static void example3DynamicSwitch(List<Transaction> transactions) {
        String clientToSearch = "C1231006815";

        // Inicialmente com List
        TransactionRepository repository = new TransactionListRepository(transactions);
        Optional<Transaction> result = repository.findByOriginName(clientToSearch);
        System.out.println("Com List: " + (result.isPresent() ? "✅ Encontrado" : "❌ Não encontrado"));

        // Trocar para Map sem mudar o código que usa o repositório
        repository = new TransactionMapRepository(transactions);
        result = repository.findByOriginName(clientToSearch);
        System.out.println("Com Map:  " + (result.isPresent() ? "✅ Encontrado" : "❌ Não encontrado"));

        System.out.println("\n💡 Note: O código cliente não mudou, apenas o repositório!");
    }

    /**
     * Exemplo 4: Benchmark completo comparando performance
     */
    private static void example4Benchmark(List<Transaction> transactions) {
        // Usar o último cliente como pior caso
        String clientToSearch = transactions.getLast().origin().name();

        System.out.println("Buscando: " + clientToSearch + " (última transação = PIOR CASO)\n");

        // ===== TESTE COM LIST =====
        TransactionRepository listRepository = new TransactionListRepository(transactions);

        long startList = System.nanoTime();
        Optional<Transaction> resultList = listRepository.findByOriginName(clientToSearch);
        long endList = System.nanoTime();
        long timeList = endList - startList;

        System.out.println("TransactionListRepository (O(n)):");
        System.out.println("  ⏱️  Tempo: " + timeList + " nanosegundos");
        System.out.println("     (" + (timeList / 1_000.0) + " microssegundos)");
        System.out.println("  📝 Resultado: " + (resultList.isPresent() ? "✅ Encontrado" : "❌ Não encontrado"));

        // ===== TESTE COM MAP =====
        TransactionRepository mapRepository = new TransactionMapRepository(transactions);

        long startMap = System.nanoTime();
        Optional<Transaction> resultMap = mapRepository.findByOriginName(clientToSearch);
        long endMap = System.nanoTime();
        long timeMap = endMap - startMap;

        System.out.println("\nTransactionMapRepository (O(1)):");
        System.out.println("  ⏱️  Tempo: " + timeMap + " nanosegundos");
        System.out.println("     (" + (timeMap / 1_000.0) + " microssegundos)");
        System.out.println("  📝 Resultado: " + (resultMap.isPresent() ? "✅ Encontrado" : "❌ Não encontrado"));

        // ===== ANÁLISE =====
        System.out.println("\n📊 Análise de Performance:");
        long ratio = Math.max(timeList / Math.max(timeMap, 1), 1);
        System.out.println("  🚀 List foi " + ratio + "x mais LENTO que Map");
        System.out.println("  ⚡ Economia de tempo: " + (timeList - timeMap) + " nanosegundos");
        System.out.println("  💰 Economia percentual: " +
            String.format("%.1f%%", ((timeList - timeMap) * 100.0 / timeList)));

        System.out.println("\n✨ Conclusão:");
        if (ratio > 100) {
            System.out.println("  🏆 Map é DRAMATICAMENTE mais eficiente!");
        } else if (ratio > 10) {
            System.out.println("  🏆 Map é MUITO mais eficiente!");
        } else {
            System.out.println("  🏆 Map é mais eficiente!");
        }
    }
}

/*
 * SAÍDA ESPERADA (exemplo com 50.000 registros):
 *
 * =================================================================
 * ✅ Carregadas 50000 transações
 *
 * === Exemplo 1: Usando List (O(n)) ===
 * ✅ Encontrado: C1231006815
 *    Tipo: PAYMENT
 *    Valor: 9839.64
 * ❌ Não encontrado: C12345
 * ✅ Encontrado: C1868032458
 *    Tipo: TRANSFER
 *    Valor: 12345.67
 *
 * === Exemplo 2: Usando Map (O(1)) ===
 * ✅ Encontrado: C1231006815
 *    Tipo: PAYMENT
 *    Valor: 9839.64
 * ❌ Não encontrado: C12345
 * ✅ Encontrado: C1868032458
 *    Tipo: TRANSFER
 *    Valor: 12345.67
 *
 * === Exemplo 3: Trocar Implementação Dinamicamente ===
 * Com List: ✅ Encontrado
 * Com Map:  ✅ Encontrado
 *
 * 💡 Note: O código cliente não mudou, apenas o repositório!
 *
 * === Exemplo 4: Benchmark Completo ===
 * Buscando: C1868032458 (última transação = PIOR CASO)
 *
 * TransactionListRepository (O(n)):
 *   ⏱️  Tempo: 2456789 nanosegundos
 *      (2456.789 microssegundos)
 *   📝 Resultado: ✅ Encontrado
 *
 * TransactionMapRepository (O(1)):
 *   ⏱️  Tempo: 1234 nanosegundos
 *      (1.234 microssegundos)
 *   📝 Resultado: ✅ Encontrado
 *
 * 📊 Análise de Performance:
 *   🚀 List foi 1991x mais LENTO que Map
 *   ⚡ Economia de tempo: 2455555 nanosegundos
 *   💰 Economia percentual: 99.9%
 *
 * ✨ Conclusão:
 *   🏆 Map é DRAMATICAMENTE mais eficiente!
 * =================================================================
 */

