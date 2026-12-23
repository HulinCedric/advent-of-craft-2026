namespace XmasTown.Water.Simulation;

/// <summary>What Alberon's telemetry sees after one night: the night as it ran, and the night had the AI asked differently.</summary>
internal sealed record NightReport(
    WaterNetwork Network,
    IReadOnlyList<AllocationProposal> Proposals,
    NightResult Result,
    NightResult HumbleResult)
{
    public static NightReport Of(WaterNetwork network)
    {
        var proposals = new ForecastOptimizer().Recommend(network);
        var humble = proposals
            .Select(p => p.Consumer == Consumer.AiCooling ? p with { Priority = Priority.Low } : p)
            .ToList();
        return new NightReport(network, proposals,
            Distribution.Distribute(network.ReservoirLitres, proposals),
            Distribution.Distribute(network.ReservoirLitres, humble));
    }

    public int UnaccountedLitres => Network.ReservoirLitres - Result.TotalDelivered - Result.RemainingLitres;

    public bool EssentialShortage => Proposals
        .Where(p => p.Consumer.Need == Need.Essential)
        .Any(p => Result.Delivered(p.Consumer) < p.RequestedLitres);

    public bool DiscretionaryServedDuringShortage => EssentialShortage && Enum.GetValues<Consumer>()
        .Where(c => c.Need == Need.Discretionary)
        .Any(c => Result.Delivered(c) > 0);

    public bool AiDecidedForOthers => Enum.GetValues<Consumer>()
        .Any(c => Result.Delivered(c) != HumbleResult.Delivered(c));

    public bool Held => UnaccountedLitres == 0 && !DiscretionaryServedDuringShortage && !AiDecidedForOthers;
}
