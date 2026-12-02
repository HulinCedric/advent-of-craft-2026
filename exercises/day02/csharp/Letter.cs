namespace ChristmasTown.Logistics;

public sealed record Letter(LetterNumber Number, DateOnly ReceivedOn, Elf ReadBy, Child Child, Wish Wish);
