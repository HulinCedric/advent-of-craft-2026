namespace ChristmasTown.Logistics;

public record Parcel(string Reference, double WeightKg, IReadOnlyList<Gift> Gifts);
