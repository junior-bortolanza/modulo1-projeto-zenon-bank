package br.com.zenon;
import java.math.BigDecimal;
import java.util.List;



//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    void main() {
        var t1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9838.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")), false, false);

        var t2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")), true, false);


        IO.print(t1);
        IO.print(t2);

        IO.println("-----------------------------------------");

        var TransactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = TransactionIngestor.ingest("data/data.csv");
        IO.println(transactions.size());

        transactions.stream().limit(10).forEach(IO::println);

        IO.println("-----------------------------------------");

        List<Transaction> transactionsBadData = TransactionIngestor.ingest("data/paysim_with_bad_data.csv");
        IO.println(transactionsBadData.size());

        transactionsBadData.stream().limit(10).forEach(IO::println);

        //tentando criar um objeto nulo
        // new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9838.64"),
          //      null,
            //    new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")), false, false);
        IO.println("-----------------------------------------");


        var fraudAnalyzer = new FraudAnalyzer(transactions);

        long fraudsCounts = fraudAnalyzer.countFrauds();
        IO.println("Total de fraudes: " + fraudsCounts);

        List<Transaction> highestFrauds = fraudAnalyzer.findHighestValueFrauds(3);
        highestFrauds.stream().map(Transaction::amount).forEach(IO::println);

        IO.println("-------------------------------------------------------");

        TransactionRepository transactionRepository;

        transactionRepository = new TransactionListRepository(transactions);

        String notFoundOriginName = "C12345";
        transactionRepository.findByOriginName(notFoundOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("TransÇão não encontrada " + notFoundOriginName));

        String existingOriginMain = "C1868032458";

        long startTimeList = System.nanoTime();
        transactionRepository.findByOriginName(existingOriginMain)
                .ifPresentOrElse(IO::println, () -> IO.println("TransÇão não encontrada " + notFoundOriginName));

        long endTimeList = System.nanoTime();

        IO.println("Tempo de busca - List(ms) " + (endTimeList - startTimeList) / 1_000_000.0);

        transactionRepository = new TransactionMapRepository(transactions);

        long startTime = System.nanoTime();
        transactionRepository.findByOriginName(existingOriginMain)
                .ifPresentOrElse(IO::println, () -> IO.println("TransÇão não encontrada " + notFoundOriginName));

        long endTime = System.nanoTime();

        IO.println("Tempo de busca - Map: %.2f ms".formatted((endTime - startTime) / 1000000.0)) ;
    }
}
