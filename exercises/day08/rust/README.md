# Leak Alerts (Rust)

**Requires / Nécessite :** Rust 1.85+ and Cargo.

```shell
cargo test
```

| Java | Rust |
|---|---|
| `LeakAlerts.alertsFor`, `nightCoverage` | `LeakAlerts::alerts_for`, `night_coverage` in `src/lib.rs` |
| `ReadingStore`, `Pager` | `FnMut` callbacks returning `std::io::Result` |
