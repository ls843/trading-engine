package com.example.engine.model;

import java.time.Instant;

public record Trade(long tradeId, long accountId, String symbol, long quantity, double price, Side side, Instant timestamp) {}
