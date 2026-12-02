using ChristmasTown.Logistics.Shared;

namespace ChristmasTown.Logistics.Letters;

public sealed record Letter(LetterNumber Number, DateOnly ReceivedOn, Elf ReadBy, Child Child, Wish Wish);
