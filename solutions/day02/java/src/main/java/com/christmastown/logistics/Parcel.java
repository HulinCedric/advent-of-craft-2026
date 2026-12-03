package com.christmastown.logistics;

import java.util.List;

public record Parcel(String reference, double weightKg, List<Gift> gifts) {
}
