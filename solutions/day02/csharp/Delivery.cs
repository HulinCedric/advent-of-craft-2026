namespace ChristmasTown.Logistics;

public record Delivery(int SlipNumber, DateOnly Date, int Sleigh, Elf Loader, Parcel Parcel, Child Recipient,
                       Dock DispatchedFrom, DeliveryStatus Status);
