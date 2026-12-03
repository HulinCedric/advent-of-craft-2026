namespace ChristmasTown.Logistics;

public record WishLetter(int Number, DateOnly ReceivedOn, Elf Reader, Child Child, Toy Wish, WishLetterStatus Status);
