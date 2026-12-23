package town.xmas.water;

public record AllocationProposal(
        Consumer consumer,
        int requestedLitres,
        Priority priority
) {
}
