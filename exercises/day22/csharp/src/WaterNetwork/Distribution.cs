namespace XmasTown.Water;

public static class Distribution
{
    public static NightResult Distribute(int reservoirLitres, IReadOnlyList<AllocationProposal> proposals)
    {
        var tiers = proposals
            .GroupBy(proposal => proposal.Priority)
            .OrderBy(tier => tier.Key);

        var deliveries = new Dictionary<Consumer, int>();
        var remaining = reservoirLitres;

        foreach (var tier in tiers)
        {
            var tierDemand = tier.Sum(proposal => proposal.RequestedLitres);
            if (tierDemand <= remaining)
            {
                foreach (var proposal in tier)
                {
                    deliveries[proposal.Consumer] = proposal.RequestedLitres;
                }
                remaining -= tierDemand;
            }
            else
            {
                // Not enough for this tier: share what is left fairly, in proportion to each request.
                foreach (var proposal in tier)
                {
                    var share = (int)Math.Round(
                        (double)remaining * proposal.RequestedLitres / tierDemand, MidpointRounding.AwayFromZero);
                    deliveries[proposal.Consumer] = share;
                }
                remaining = 0;
            }
        }

        return new NightResult(deliveries, remaining);
    }
}
