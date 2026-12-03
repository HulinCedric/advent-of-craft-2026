using FluentAssertions;

namespace ChristmasTown.Gifts.Tests;

public class GiftAllocatorTableShould
{
    [Theory]
    //          name     age  nice   gifts  rule
    [InlineData("Carol", 13, false,  1, "an older child off the nice list gets a single gift")]
    [InlineData("Carol", 13, true,   3, "a child on the nice list gets two more gifts")]
    [InlineData("Carol", 12, false,  2, "a young child gets a safety toy")]
    [InlineData("Carol", 10, true,   4, "a young child on the nice list gets no holiday season bonus")]
    [InlineData("Carol",  9, false,  2, "a little child off the nice list gets no holiday season bonus")]
    [InlineData("Carol",  9, true,   5, "a little child on the nice list gets a holiday season bonus")]
    [InlineData("Timmy", 13, false,  2, "the mayor's kid gets double")]
    [InlineData("Timmy", 13, true,   6, "the mayor's kid gets his nice list gifts doubled")]
    [InlineData("Timmy", 12, false,  4, "the mayor's kid gets his safety toy doubled")]
    [InlineData("Timmy",  9, true,   9, "the mayor's kid gets his holiday season bonus after doubling his gifts")]
    public void Allocate_gifts_by_rule(string name, int age, bool nice, int gifts, string rule) =>
        new GiftAllocator(new AnnualReport())
            .Allocate(name, age, nice)
            .Should().Be(gifts, because: rule);

    [Fact]
    public void Record_every_allocation_in_the_annual_report()
    {
        var annualReport = new AnnualReport();
        var allocator = new GiftAllocator(annualReport);

        allocator.Allocate("Carol", 13, false);
        allocator.Allocate("Timmy", 13, true);

        annualReport.TotalGifts.Should().Be(7);
    }
}
