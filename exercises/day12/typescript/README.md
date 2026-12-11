# Santa's Workshop Credit Bureau (TypeScript)

**Requires / Nécessite:** Node.js 24 LTS (npm)

```shell
npm ci
npm test
```

One test / Un seul test:

```shell
npm test -- -t "should approve when elf has good record"
```

- Code: [`creditBureau.ts`](src/creditBureau.ts)
- Tests: [`creditBureau.test.ts`](test/creditBureau.test.ts)
- Brief identifiers / Identifiants de l'énoncé: `evaluate`, `yearsOfService`, `approvedBudget`, `"rejected"`.
- Budgets: `Decimal` (`decimal.js`).
