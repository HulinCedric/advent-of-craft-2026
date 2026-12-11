# Sleigh Dispatch (Rust)

**Requires:** Rust stable (edition 2024) and cargo-mutants:

```bash
cargo install --locked cargo-mutants
```

Run the tests:

```bash
cargo test
```

Undo a change to the dispatcher (`git diff src` should be empty when you are done):

```bash
git checkout -- src
```

The mutation report (cargo-mutants). The console prints each survivor as `MISSED`; the list is also in
`mutants.out/missed.txt`:

```bash
cargo mutants
```

Cargo has no coverage report of its own; `cargo llvm-cov` is one if you have it.

The dispatcher lives in `src/dispatcher.rs`, its tests in `tests/dispatcher.rs` (mockall).
