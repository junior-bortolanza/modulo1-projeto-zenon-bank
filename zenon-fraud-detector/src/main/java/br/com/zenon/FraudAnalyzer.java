package br.com.zenon;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class FraudAnalyzer {

    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transaction) {
        Objects.requireNonNull(transaction);
        this.transactions = transaction;
    }

    public long countFrauds() {
        return transactions.stream()
                .filter(Transaction::isFraud)
                .count();
    }

    public List<Transaction> findHighestValueFrauds(int limit) {
        return transactions.stream()
                .filter(Transaction::isFraud)
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .limit(limit)
                .toList();
    }
}
