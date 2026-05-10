package br.com.zenon.repository;

import br.com.zenon.model.Transaction;

import java.util.List;
import java.util.Optional;

/**
 * Implementação que usa List para buscar transações.
 * Complexidade: O(n) - pior caso
 */
public class TransactionListRepository implements TransactionRepository {

    private final List<Transaction> transactions;

    public TransactionListRepository(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        return transactions.stream()
                .filter(t -> t.origin().name().equals(originName))
                .findFirst();
    }
}

