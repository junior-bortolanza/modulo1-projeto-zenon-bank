package br.com.zenon;

import java.math.BigDecimal;

public record Transaction(
        int step,
        TransactionType PAYMENT,
        BigDecimal amount,
        TransactionCustomer origin,
        TransactionCustomer recipient,
        boolean isFraud,
        boolean isFlaggedFraud)

{
    public Transaction {
        if(step <= 0)  throw new IllegalArgumentException("Valor do Step deve ser positivo " + step);
        if(amount.signum() < 0) throw new IllegalArgumentException("Valor do Amount deve ser positivo ou zero " + amount);

    }
}
