using FsCheck;
using FsCheck.Fluent;

namespace XmasTown.Water.Tests;

/// <summary>From 0 to 20,000 litres.</summary>
public sealed record Reservoir(int Litres);

/// <summary>One proposal per consumer, any quantity, any priority.</summary>
public sealed record Proposals(IReadOnlyList<AllocationProposal> All)
{
    public override string ToString() => string.Concat(All.Select(proposal =>
        $"{Environment.NewLine}    {proposal.Consumer} asks for {proposal.RequestedLitres} L, priority {proposal.Priority}"));
}

/// <summary>
/// What FsCheck can hand to a property: ask for a <see cref="Reservoir"/>, some <see cref="Proposals"/>
/// or a whole <see cref="WaterNetwork"/> as a parameter.
/// </summary>
public static class Generators
{
    private static readonly Consumer[] Consumers = Enum.GetValues<Consumer>();

    public static Arbitrary<Reservoir> Reservoirs() => Arb.From(
        ReservoirLitres().Select(litres => new Reservoir(litres)),
        reservoir => Smaller(reservoir.Litres).Select(litres => new Reservoir(litres)));

    public static Arbitrary<Proposals> AllProposals() => Arb.From(
        Gen.CollectToList(Consumers, Proposal).Select(all => new Proposals(all)),
        proposals => Shrink(proposals.All, Halved, Smaller).Select(all => new Proposals(all)));

    /// <summary>A whole night in town: a reservoir and last night's meters.</summary>
    public static Arbitrary<WaterNetwork> Networks() => Arb.From(
        from reservoir in ReservoirLitres()
        from readings in Gen.CollectToList(Consumers, Meter)
        select new WaterNetwork(reservoir, readings),
        network => Smaller(network.ReservoirLitres).Select(litres => network with { ReservoirLitres = litres })
            .Concat(Shrink(network.Readings, Halved, Smaller).Select(readings => network with { Readings = readings })));

    private static Gen<int> ReservoirLitres() => Gen.Choose(0, 20_000);

    private static Gen<int> Litres() => Gen.Choose(0, 10_000);

    private static Gen<AllocationProposal> Proposal(Consumer consumer) =>
        from litres in Litres()
        from priority in Gen.Elements(Enum.GetValues<Priority>())
        select new AllocationProposal(consumer, litres, priority);

    private static Gen<Reading> Meter(Consumer consumer) =>
        Litres().Select(litres => new Reading(consumer, litres));

    private static AllocationProposal Halved(AllocationProposal proposal) =>
        proposal with { RequestedLitres = proposal.RequestedLitres / 2 };

    private static Reading Halved(Reading reading) => reading with { Litres = reading.Litres / 2 };

    private static IEnumerable<AllocationProposal> Smaller(AllocationProposal proposal) =>
        Smaller(proposal.RequestedLitres).Select(litres => proposal with { RequestedLitres = litres });

    private static IEnumerable<Reading> Smaller(Reading reading) =>
        Smaller(reading.Litres).Select(litres => reading with { Litres = litres });

    private static IEnumerable<int> Smaller(int litres)
    {
        for (var step = litres; step > 0; step /= 2)
        {
            yield return litres - step;
        }
    }

    private static IEnumerable<IReadOnlyList<T>> Shrink<T>(
        IReadOnlyList<T> all, Func<T, T> halved, Func<T, IEnumerable<T>> smaller)
    {
        IReadOnlyList<T> allHalved = [.. all.Select(halved)];
        if (!allHalved.SequenceEqual(all))
        {
            yield return allHalved;
        }

        for (var i = 0; i < all.Count; i++)
        {
            foreach (var candidate in smaller(all[i]))
            {
                yield return [.. all.Take(i), candidate, .. all.Skip(i + 1)];
            }
        }
    }
}
