# Sleigh Dispatch (C#)

**Requires:** .NET 10 SDK

Run the tests:

```bash
dotnet test
```

Tests and the coverage table (printed at the end of the run):

```bash
dotnet test -p:CollectCoverage=true
```

Undo a change to the dispatcher (`git diff src` should be empty when you are done):

```bash
git checkout -- src
```

A small commit of your test changes each time you think you have killed a mutant gives you a checkpoint to come back to.

The mutation report (Stryker.NET, a local tool installed by `dotnet tool restore`). The console lists every mutant of
the dispatcher with its status, the survivors marked `[Survived]`; the HTML report is in
`StrykerOutput/<date>/reports/mutation-report.html`:

```bash
dotnet tool restore
dotnet stryker
```

The dispatcher lives in `src/SleighDispatch/SleighDispatcher.cs`, its tests in
`tests/SleighDispatch.Tests/SleighDispatcherTest.cs` (xUnit, NSubstitute).
