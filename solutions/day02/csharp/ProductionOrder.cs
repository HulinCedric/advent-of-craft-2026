namespace ChristmasTown.Logistics;

public record ProductionOrder(string Number, DateOnly DueOn, Toy Toy, int Quantity,
                              IReadOnlyList<WishLetter> CoveredLetters, Elf Maker, Elf Checker, ProductionStatus Status);
