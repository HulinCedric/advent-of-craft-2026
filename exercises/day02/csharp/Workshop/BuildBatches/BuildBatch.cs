using ChristmasTown.Logistics.AcrossTheTown;

namespace ChristmasTown.Logistics.Workshop.BuildBatches;

public sealed record BuildBatch(
    BuildBatchNumber Number,
    DateOnly DueOn,
    Toy Toy,
    int ToysBuilt,
    IReadOnlyList<LetterNumber> ForWishesInLetters,
    Elf MadeBy,
    Elf CheckedBy,
    BatchStatus Status);
