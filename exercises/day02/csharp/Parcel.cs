namespace ChristmasTown.Logistics;

public sealed record Parcel(
    ParcelNumber Number,
    Weight Weight,
    IReadOnlyList<Gift> Gifts,
    Child Child,
    Sender Sender,
    Dock Dock,
    ParcelStatus Status);
