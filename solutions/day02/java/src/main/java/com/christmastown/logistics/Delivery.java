package com.christmastown.logistics;

import java.time.LocalDate;

public record Delivery(int slipNumber, LocalDate date, int sleigh, Elf loader, Parcel parcel, Child recipient,
                       Dock dispatchedFrom, DeliveryStatus status) {
}
