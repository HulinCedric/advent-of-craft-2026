using System.Text;
using ApprovalTests;
using ApprovalTests.Reporters;

namespace ChristmasTown.Gifts.Tests;

/// <summary>
/// Approval test: the allocator's behavior must match the approved baseline
/// (GiftAllocatorApprovalTests.AllocationMatchesApprovedBaseline.approved.txt, next to this file).
///
/// The baseline was captured from the LEGACY code before the refactor. If this
/// test fails, you changed behavior, even if the change "looks like a fix."
/// </summary>
[UseReporter(typeof(DiffReporter))]
public class GiftAllocatorApprovalTests
{
    private readonly GiftAllocator _allocator = new();

    [Fact]
    public void AllocationMatchesApprovedBaseline()
    {
        var report = new StringBuilder();

        report.Append(Line("Carol", 20, false));        // base: naughty adult
        report.Append(Line("Alice", 20, true));         // nice: +2
        report.Append(Line("Carol", 12, false));        // under 13: +1
        report.Append(Line("Carol", 13, false));        // 13: no bonus (the comment says 18)
        report.Append(Line("Timmy", 20, false));        // Timmy: doubled
        report.Append(Line("Timmy", 8, true));          // doubled BEFORE the little-nice bonus
        report.Append(Line("Emma", 8, true));           // nice and under 10: +1
        report.Append(Line("Emma", 12, true));          // ...and nice at 12
        report.Append($"TOTAL|{GiftAllocator.TotalGifts}\n");

        Approvals.Verify(report.ToString());
    }

    private string Line(string name, int age, bool nice) =>
        $"{name},{age},{(nice ? "true" : "false")} -> {_allocator.Allocate(name, age, nice)}\n";
}
