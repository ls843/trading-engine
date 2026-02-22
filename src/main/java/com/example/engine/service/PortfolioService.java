package com.example.engine.service;

import com.example.engine.model.Position;
import java.util.concurrent.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class PortfolioService {
    private final ConcurrentMap<String, Position> positions = new ConcurrentHashMap<>();
    private final ConcurrentMap<Long, ReentrantLock> accountLocks = new ConcurrentHashMap<>();

    private String key(long accountId, String symbol) { return accountId+"|"+symbol; }

    public ReentrantLock lockForAccount(long accountId) {
        return accountLocks.computeIfAbsent(accountId, k -> new ReentrantLock());
    }

    public long getQty(long accountId, String symbol) {
        Position p = positions.get(key(accountId, symbol));
        return p == null ? 0L : p.getQuantity();
    }

    public void setQty(long accountId, String symbol, long qty) {
        positions.compute(key(accountId, symbol), (k, v) -> {
            if (v == null) return new Position(accountId, symbol, qty);
            v.setQuantity(qty);
            return v;
        });
    }

    public Map<String, Position> snapshot() {
        return new HashMap<>(positions);
    }
}
