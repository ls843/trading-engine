package com.example.engine.service;

import com.example.engine.model.*;
import com.example.engine.repo.*;
import javax.sql.DataSource;
import java.sql.*;
import java.util.concurrent.locks.ReentrantLock;

public class TradeProcessor {
    private final DataSource ds;
    private final TradeRepository tradeRepo;
    private final PositionRepository posRepo;
    private final PortfolioService portfolio;

    public TradeProcessor(DataSource ds, PortfolioService portfolio) {
        this.ds = ds;
        this.tradeRepo = new TradeRepository(ds);
        this.posRepo = new PositionRepository(ds);
        this.portfolio = portfolio;
    }

    public void init() throws SQLException {
        tradeRepo.initSchema();
        posRepo.initSchema();
    }

    public void process(Trade t) throws Exception {
        if (t.quantity() <= 0) throw new IllegalArgumentException("Quantity must be positive");
        ReentrantLock lock = portfolio.lockForAccount(t.accountId());
        lock.lock();
        try (Connection c = ds.getConnection()) {
            c.setAutoCommit(false);
            try {
                long current = posRepo.getPositionForUpdate(c, t.accountId(), t.symbol());
                long newQty = current + (t.side() == Side.BUY ? t.quantity() : -t.quantity());
                if (newQty < 0) throw new IllegalStateException("Insufficient position to SELL");
                tradeRepo.insert(c, t);
                posRepo.upsertPosition(c, t.accountId(), t.symbol(), newQty);
                c.commit();
                // Update in-memory after commit to stay consistent with DB
                portfolio.setQty(t.accountId(), t.symbol(), newQty);
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        } finally {
            lock.unlock();
        }
    }
}
