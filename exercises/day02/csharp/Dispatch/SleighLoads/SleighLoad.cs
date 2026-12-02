using ChristmasTown.Logistics.AcrossTheTown;
using ChristmasTown.Logistics.Dispatch.Parcels;

namespace ChristmasTown.Logistics.Dispatch.SleighLoads;

public sealed record SleighLoad(
    SleighLoadNumber Number,
    DateOnly LoadedOn,
    Sleigh Sleigh,
    Elf LoadedBy,
    IReadOnlyList<ParcelNumber> Parcels);
