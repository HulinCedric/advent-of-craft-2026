package com.christmastown.logistics;

import java.time.LocalDate;
import java.util.List;

public record ProductionOrder(String number, LocalDate dueOn, Toy toy, int quantity, List<WishLetter> coveredLetters,
                              Elf maker, Elf checker, ProductionStatus status) {
}
