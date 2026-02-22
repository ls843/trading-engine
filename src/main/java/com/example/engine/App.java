package com.example.engine;

import com.example.engine.db.Database;
import com.example.engine.model.*;
import com.example.engine.service.*;
import com.example.engine.util.*;
import com.example.engine.report.*;
import javax.sql.DataSource;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

public class App {
    public static void main(String[] args) throws Exception {
        Path csv = args.length>0 ? Paths.get(args[0]) : Paths.get("data/trades.csv");
        List<Trade> all = CsvLoader.load(csv);

        DataSource ds = Database.init();
        PortfolioService portfolio = new PortfolioService();
        TradeProcessor processor = new TradeProcessor(ds, portfolio);
        processor.init();

        // Partition by account to preserve per-account time ordering, but run accounts concurrently
        Map<Long, List<Trade>> byAcct = all.stream()
                .collect(Collectors.groupingBy(Trade::accountId));
        byAcct.values().forEach(list -> list.sort(Comparator.comparing(Trade::timestamp)));

        ExecutorService pool = Executors.newFixedThreadPool(Math.min(8, Runtime.getRuntime().availableProcessors()));
        List<Future<?>> futures = new ArrayList<>();
        List<Trade> acceptedTrades = Collections.synchronizedList(new ArrayList<>());

        for (Map.Entry<Long, List<Trade>> e : byAcct.entrySet()) {
            List<Trade> seq = e.getValue();
            futures.add(pool.submit(() -> {
                for (Trade t : seq) {
                    try { processor.process(t); acceptedTrades.add(t); }
                    catch (Exception ex) { System.err.println("Rejected trade "+t.tradeId()+": "+ex.getMessage()); }
                }
            }));
        }

        for (Future<?> f : futures) f.get();
        pool.shutdown();

        // Reports using Streams over **accepted** trades
        Map<Long, ReportGenerator.AccountPositionSummary> posByAcct = ReportGenerator.positionByAccount(acceptedTrades.stream());
        System.out.println("=== Positions by Account (from executed trades) ===");
        posByAcct.forEach((acct, summary) -> {
            String positions = summary.positions.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey()+":"+e.getValue())
                .collect(Collectors.joining(", "));
            System.out.println("Account "+acct+" -> "+positions);
        });

        Map<String, Long> volBySym = ReportGenerator.totalVolumeBySymbol(acceptedTrades.stream());
        System.out.println("=== Total Volume by Symbol ===");
        volBySym.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> System.out.println(e.getKey()+": "+e.getValue()));

        Map<String, Double> notionals = ReportGenerator.notionalBySymbol(acceptedTrades.stream());
        System.out.println("=== Notional Traded by Symbol ===");
        notionals.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> System.out.println(e.getKey()+": "+String.format("%.2f", e.getValue())));

        System.out.println("=== In-memory Portfolio Snapshot ===");
        portfolio.snapshot().values().stream()
            .collect(Collectors.groupingBy(Position::getAccountId))
            .forEach((acct, list) -> {
                String positions = list.stream().sorted(Comparator.comparing(Position::getSymbol))
                    .map(p -> p.getSymbol()+":"+p.getQuantity())
                    .collect(Collectors.joining(", "));
                System.out.println("Account "+acct+" -> "+positions);
            });

        System.out.println("Done.");
    }
}
