package com.example.engine.util;

import com.example.engine.model.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

public class CsvLoader {
    public static List<Trade> load(Path path) throws Exception {
        try (Stream<String> lines = Files.lines(path)) {
            return lines.skip(1)
                    .filter(s -> !s.isBlank())
                    .map(CsvLoader::parse)
                    .collect(Collectors.toList());
        }
    }

    private static Trade parse(String line) {
        // naive CSV split; safe for our simple file
        String[] p = line.split(",");
        long tradeId = Long.parseLong(p[0].trim());
        long accountId = Long.parseLong(p[1].trim());
        String symbol = p[2].trim();
        long qty = Long.parseLong(p[3].trim());
        double price = Double.parseDouble(p[4].trim());
        Side side = Side.valueOf(p[5].trim());
        Instant ts = Instant.parse(p[6].trim()+"Z"); // assuming local time without zone; append Z
        return new Trade(tradeId, accountId, symbol, qty, price, side, ts);
    }
}
