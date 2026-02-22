package com.example.engine.model;

import java.util.Objects;

public class Position {
    private final long accountId;
    private final String symbol;
    private long quantity; // net position

    public Position(long accountId, String symbol, long quantity) {
        this.accountId = accountId;
        this.symbol = symbol;
        this.quantity = quantity;
    }

    public long getAccountId() { return accountId; }
    public String getSymbol() { return symbol; }
    public synchronized long getQuantity() { return quantity; }
    public synchronized void setQuantity(long q) { this.quantity = q; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position other = (Position)o;
        return accountId == other.accountId && symbol.equals(other.symbol);
    }

    @Override public int hashCode() { return Objects.hash(accountId, symbol); }
}
