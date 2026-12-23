namespace XmasTown.Water;

public static class Distribution
{
    private static readonly Need[] ServingOrder = [Need.Essential, Need.Discretionary];

    public static NightResult Distribute(int reservoirLitres, IReadOnlyList<AllocationProposal> proposals)
    {
        var deliveries = new Dictionary<Consumer, int>();
        var remaining = reservoirLitres;

        foreach (var need in ServingOrder)
        {
            var tier = TierOf(need, proposals);
            var shortTier = DemandOf(tier) > remaining;
            var served = Serve(tier, remaining);
            foreach (var (consumer, litres) in served)
            {
                deliveries[consumer] = litres;
            }
            remaining -= served.Values.Sum();
            if (shortTier)
            {
                break;
            }
        }

        return new NightResult(deliveries, remaining);
    }

    private static List<AllocationProposal> TierOf(Need need, IReadOnlyList<AllocationProposal> proposals) =>
        proposals.Where(proposal => proposal.Consumer.Need == need).ToList();

    private static long DemandOf(List<AllocationProposal> tier) =>
        tier.Sum(proposal => (long)proposal.RequestedLitres);

    private static Dictionary<Consumer, int> Serve(List<AllocationProposal> tier, int available)
    {
        var demand = DemandOf(tier);
        return tier.ToDictionary(
            proposal => proposal.Consumer,
            proposal => demand <= available
                ? proposal.RequestedLitres
                : ShareRoundedDown(available, proposal.RequestedLitres, demand));
    }

    private static int ShareRoundedDown(int available, int requested, long demand) =>
        (int)((long)available * requested / demand);
}
