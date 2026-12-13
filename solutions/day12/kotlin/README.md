# Santa's Workshop Credit Bureau (Kotlin)

**Requires / Nécessite:** JDK 21+

```shell
./gradlew test
```

Windows (PowerShell):

```powershell
.\gradlew.bat test
```

One test / Un seul test:

```shell
./gradlew test --tests "*CreditBureauTest.shouldApproveWhenElfHasGoodRecord"
```

- Code: [`CreditBureau.kt`](src/main/kotlin/com/christmastown/creditbureau/CreditBureau.kt)
- Tests: [`CreditBureauTest.kt`](src/test/kotlin/com/christmastown/creditbureau/CreditBureauTest.kt)
- Brief identifiers / Identifiants de l'énoncé: `evaluate`, `yearsOfService`, `approvedBudget`, `AllocationResult.REJECTED`.
