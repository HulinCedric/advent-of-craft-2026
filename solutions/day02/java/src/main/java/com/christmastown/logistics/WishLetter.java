package com.christmastown.logistics;

import java.time.LocalDate;

public record WishLetter(int number, LocalDate receivedOn, Elf reader, Child child, Toy wish, WishLetterStatus status) {
}
