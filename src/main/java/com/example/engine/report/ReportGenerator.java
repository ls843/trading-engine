package com.example.engine.report;

import com.example.engine.model.*;
import java.util.*;
import java.util.stream.*;

public class ReportGenerator {
    public static class AccountPositionSummary {
        public final long accountId;
        public final Map<String, Long> positions;
        public AccountPositionSummary(long accountId, Map<String, Long> positions) { this.accountId = accountId; this.positions = positions; }
    }

    public static Map<Long, AccountPositionSummary> positionByAccount(Stream<Trade> trades) {
        Map<Long, Map<String, Long>> agg = trades.collect(Collectors.groupingBy(
                Trade::accountId,
                Collectors.groupingBy(Trade::symbol,
                    Collectors.reducing(0L, t -> t.side()==Side.BUY? t.quantity(): -t.quantity(), Long::sum))
        ));
        return agg.entrySet().stream().collect(Collectors.toMap(
                e -> e.getKey(),
                e -> new AccountPositionSummary(e.getKey(), e.getValue())
        ));
    }

    public static Map<String, Long> totalVolumeBySymbol(Stream<Trade> trades) {
        return trades.collect(Collectors.groupingBy(Trade::symbol, Collectors.summingLong(Trade::quantity)));
    }

    public static Map<String, Double> notionalBySymbol(Stream<Trade> trades) {
        return trades.collect(Collectors.groupingBy(Trade::symbol, Collectors.summingDouble(t -> t.price()*t.quantity())));
    }
}
