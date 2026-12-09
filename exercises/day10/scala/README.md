# Sleigh Dispatch (Scala)

**Requires:** JDK 21+, sbt (the project pins sbt 2.1.1)

Run the tests (`sbt testFull` reruns all of them, whatever changed):

```bash
sbt test
```

Tests and the coverage report (`target/out/jvm/scala-3.10.1/sleigh-dispatch/classes/scoverage-report/index.html`; every
line runs, and the `else` that `if cleared then …` leaves implicit counts as the one missed statement):

```bash
sbt "clean; coverage; test; coverageReport"
```

Undo a change to the dispatcher (`git diff src/main` should be empty when you are done):

```bash
git checkout -- src/main
```

A small commit of your test changes each time you think you have killed a mutant gives you a checkpoint to come back to.

The mutation report (stryker4s). The console lists each undetected mutant with its change; the HTML report is in
`target/stryker4s-report/<timestamp>/index.html`:

```bash
sbt stryker
```

The dispatcher lives in `src/main/scala/christmastown/sleighdispatch/SleighDispatcher.scala`, its tests in
`src/test/scala/christmastown/sleighdispatch/SleighDispatcherSuite.scala` (munit, hand-written stubs).
