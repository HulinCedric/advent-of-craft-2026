# Sleigh Dispatch (Kotlin)

**Requires:** JDK 21+ (Gradle comes with the wrapper; on Windows, `gradlew.bat` or `.\gradlew` in PowerShell)

Run the tests (the coverage report is written at the same time, in `build/reports/jacoco/test/html/index.html`):

```bash
./gradlew test
```

Undo a change to the dispatcher (`git diff src/main` should be empty when you are done):

```bash
git checkout -- src/main
```

A small commit of your test changes each time you think you have killed a mutant gives you a checkpoint to come back to.

The mutation report (PIT). The console shows totals only; the survivors are listed in `build/reports/pitest/mutations.csv`,
and line by line in `build/reports/pitest/index.html`:

```bash
./gradlew pitest
grep SURVIVED build/reports/pitest/mutations.csv
```

The dispatcher lives in `src/main/kotlin/com/christmastown/sleighdispatch/SleighDispatcher.kt`, its tests in
`src/test/kotlin/com/christmastown/sleighdispatch/SleighDispatcherTest.kt` (JUnit 5, MockK).
