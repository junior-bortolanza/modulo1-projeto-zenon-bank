package br.com.zenon;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


public class TransactionIngestor {

    public static final int FRAUD_LIMIT = 100_000;
    public List<Transaction> ingest(String filename)  {

        Path path = Path.of(filename);
        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                    .skip(1)
                    .limit(FRAUD_LIMIT)
                    .map(this::parseTransaction).filter(Objects::nonNull)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Error reading file:" + filename, e);
        }
    }

    private Optional<Transaction> parseTransaction(String line) {
        try {
            String[] fields = line.split(",");

            int step = Integer.parseInt(fields[0]);
            TransactionType type = TransactionType.valueOf(fields[1]);

            if(fields[2] == null || fields[2].trim().isEmpty()) throw new IllegalArgumentException("Valor de amount nao pode ser nulor ou nem vazio.");
            BigDecimal amount = new BigDecimal(fields[2]);


            var origin = new TransactionCustomer(fields[3], new BigDecimal(fields[4]), new BigDecimal(fields[5]));
            var recipient = new TransactionCustomer(fields[6], new BigDecimal(fields[7]), new BigDecimal(fields[8]));

            boolean isFraud = "1".equals(fields[9]);

            boolean isFlaggedFraud = "1".equals(fields[10]);

            return Optional.of(new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud));
        } catch (Exception e) {
            System.err.println("Error parsing line: " + line + " | " + e.getMessage());
        }
        return null;
    }

}
