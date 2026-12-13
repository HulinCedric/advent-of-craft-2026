# Santa's Workshop Credit Bureau (Java)

**Requires / Nécessite:** JDK 21+, Maven 3.9+

```shell
mvn test
```

One test / Un seul test:

```shell
mvn test "-Dtest=CreditBureauTest#shouldApproveWhenElfHasGoodRecord"
```

- Code: [`CreditBureau.java`](src/main/java/com/christmastown/creditbureau/CreditBureau.java)
- Tests: [`CreditBureauTest.java`](src/test/java/com/christmastown/creditbureau/CreditBureauTest.java)
- Brief identifiers / Identifiants de l'énoncé: `evaluate`, `yearsOfService()`, `approvedBudget()`, `AllocationResult.REJECTED`.
