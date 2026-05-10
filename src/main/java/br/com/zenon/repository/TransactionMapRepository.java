package br.com.zenon.repository;

import br.com.zenon.model.Transaction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementação que usa Map para buscar transações.
 * Complexidade: O(1) - acesso constante por chave
 */
public class TransactionMapRepository implements TransactionRepository {

    private final Map<String, Transaction> transactionMap;

    public TransactionMapRepository(List<Transaction> transactions) {
        this.transactionMap = new HashMap<>();
        for (Transaction transaction : transactions) {
            this.transactionMap.put(transaction.origin().name(), transaction);
        }
    }

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        return Optional.ofNullable(transactionMap.get(originName));
    }
}

