namespace ChristmasTown.Logistics;

public sealed record SleighLoad(
    SleighLoadNumber Number,
    DateOnly LoadedOn,
    Sleigh Sleigh,
    Elf LoadedBy,
    IReadOnlyList<Parcel> Parcels);
