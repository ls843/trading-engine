package com.example.engine.repo;

import com.example.engine.model.Trade;
import com.example.engine.model.Side;
import javax.sql.DataSource;
import java.sql.*;

public class TradeRepository {
    private final DataSource ds;
    public TradeRepository(DataSource ds) { this.ds = ds; }

    public void initSchema() throws SQLException {
        try (Connection c = ds.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS trades (" +
                    "trade_id BIGINT PRIMARY KEY, account_id BIGINT, symbol VARCHAR(32), qty BIGINT, price DOUBLE, side VARCHAR(8), ts TIMESTAMP)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_trades_acct ON trades(account_id)");
        }
    }

    public void insert(Connection c, Trade t) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO trades(trade_id, account_id, symbol, qty, price, side, ts) VALUES (?,?,?,?,?,?,?)")) {
            ps.setLong(1, t.tradeId());
            ps.setLong(2, t.accountId());
            ps.setString(3, t.symbol());
            ps.setLong(4, t.quantity());
            ps.setDouble(5, t.price());
            ps.setString(6, t.side().name());
            ps.setTimestamp(7, Timestamp.from(t.timestamp()));
            ps.executeUpdate();
        }
    }
}
