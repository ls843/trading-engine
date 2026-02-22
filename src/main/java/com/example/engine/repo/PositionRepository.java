package com.example.engine.repo;

import javax.sql.DataSource;
import java.sql.*;

public class PositionRepository {
    private final DataSource ds;
    public PositionRepository(DataSource ds) { this.ds = ds; }

    public void initSchema() throws SQLException {
        try (Connection c = ds.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS positions (" +
                    "account_id BIGINT, symbol VARCHAR(32), qty BIGINT, PRIMARY KEY(account_id, symbol))");
        }
    }

    public long getPositionForUpdate(Connection c, long accountId, String symbol) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT qty FROM positions WHERE account_id=? AND symbol=? FOR UPDATE")) {
            ps.setLong(1, accountId);
            ps.setString(2, symbol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return 0L;
    }

    public void upsertPosition(Connection c, long accountId, String symbol, long newQty) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("MERGE INTO positions (account_id, symbol, qty) KEY(account_id, symbol) VALUES (?,?,?)")) {
            ps.setLong(1, accountId);
            ps.setString(2, symbol);
            ps.setLong(3, newQty);
            ps.executeUpdate();
        }
    }
}
