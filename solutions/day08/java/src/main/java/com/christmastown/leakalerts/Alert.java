package com.christmastown.leakalerts;

import java.time.Instant;

public record Alert(String elf, int level, Instant at) {
}
