package com.example.engine.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;

public class Database {
    private static HikariDataSource ds;
    public static DataSource init() {
        if (ds != null) return ds;
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl("jdbc:h2:./target/trades;AUTO_SERVER=TRUE");
        cfg.setUsername("sa");
        cfg.setPassword("");
        cfg.setMaximumPoolSize(8);
        ds = new HikariDataSource(cfg);
        return ds;
    }
    public static DataSource get() { return ds; }
}
