namespace XmasTown.Water;

/// <summary>What a consumer's meter recorded last night, in litres.</summary>
public sealed record Reading(Consumer Consumer, int Litres);
