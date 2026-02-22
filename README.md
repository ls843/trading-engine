# High-Throughput Transaction Processing Engine

A lightweight Java 17 engine that:

- Loads trade requests from `trades.csv`.
- Validates and **concurrently** processes trades.
- Persists trades & positions to an H2 relational database (JDBC).
- Maintains **in-memory** portfolio state.
- Generates summary reports using Java **Streams**.
- Ensures **thread safety** and **data integrity** via per-account locks and DB transactions.

## Build & Run

```bash
mvn -q -f trading-engine/pom.xml clean package
java -cp trading-engine/target/trading-engine-1.0.0.jar:$(mvn -q -f trading-engine/pom.xml -Dexec.classpathScope=runtime -DincludeScope=runtime -Dexpression=project.build.outputDirectory -Dexec.executable=echo --non-recursive org.codehaus.mojo:exec-maven-plugin:3.1.0:exec) com.example.engine.App trading-engine/data/trades.csv
```

> Or simply run from your IDE with `com.example.engine.App` and program argument `trading-engine/data/trades.csv`.

## Design Highlights

- **Concurrency**: A fixed thread pool submits each trade independently. Per-account `ReentrantLock` avoids cross-account contention while ensuring account-level atomicity.
- **Validation**: Quantity must be positive; SELLs cannot take a position below zero.
- **Transactions**: For each trade, we open a JDBC transaction, `SELECT ... FOR UPDATE` the position row, validate, then `INSERT` the trade and `MERGE` the position. On any exception we `ROLLBACK`.
- **In-Memory Portfolio**: Updated **after** the DB commit to keep memory and database consistent.
- **Streams Reporting**: Uses `Collectors.groupingBy`/`reducing`/`summing*` to derive positions, volumes, and notionals.

## Schema

- `trades(trade_id, account_id, symbol, qty, price, side, ts)`
- `positions(account_id, symbol, qty)`

## Notes

- H2 DB files will be created under `./trading-engine/target/`.
- The CSV parser is intentionally simple for the provided dataset.
- To scale, consider batching, idempotency keys, and partitioning by accountId.
