# Santa's Workshop Credit Bureau (Rust)

**Requires / Nécessite:** stable Rust (2024 edition), Cargo, native linker / éditeur de liens natif

```shell
cargo test
```

One test / Un seul test:

```shell
cargo test --test credit_bureau should_approve_when_elf_has_good_record
```

- Code: [`lib.rs`](src/lib.rs)
- Tests: [`credit_bureau.rs`](tests/credit_bureau.rs)
- Brief identifiers / Identifiants de l'énoncé: `evaluate`, `years_of_service`, `approved_budget`, `AllocationResult::Rejected`.
- Budgets: `Decimal` (`rust_decimal`).
