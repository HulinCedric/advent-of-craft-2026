# Sleigh Dispatch (Java)

**Requires:** JDK 21+, Maven 3.9+

Run the tests:

```bash
mvn test
```

Tests and the coverage report (`target/site/jacoco/index.html`):

```bash
mvn verify
```

Undo a change to the dispatcher (`git diff src/main` should be empty when you are done):

```bash
git checkout -- src/main
```

A small commit of your test changes each time you think you have killed a mutant gives you a checkpoint to come back to.

The mutation report (PIT). The console shows totals only; the survivors are listed in `target/pit-reports/mutations.csv`,
and line by line in `target/pit-reports/index.html`:

```bash
mvn test-compile pitest:mutationCoverage
grep SURVIVED target/pit-reports/mutations.csv
```

The dispatcher lives in `src/main/java/com/christmastown/sleighdispatch/SleighDispatcher.java`, its tests in
`src/test/java/com/christmastown/sleighdispatch/SleighDispatcherTest.java` (JUnit 5, Mockito, AssertJ).
