using ChristmasTown.Logistics.AcrossTheTown;

namespace ChristmasTown.Logistics.LetterOffice.Letters;

public sealed record Letter(LetterNumber Number, DateOnly ReceivedOn, Elf ReadBy, Child Child, Wish Wish);
