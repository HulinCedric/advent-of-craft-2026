using ChristmasTown.Logistics.Shared;

namespace ChristmasTown.Logistics.Dispatch.SleighLoads;

public sealed record SleighLoad(
    SleighLoadNumber Number,
    DateOnly LoadedOn,
    Sleigh Sleigh,
    Elf LoadedBy,
    IReadOnlyList<ParcelNumber> Parcels);
