use chrono::NaiveDate;

#[derive(Debug, Clone, PartialEq)]
pub struct Child {
    pub name: String,
    pub age: u32,
    pub address: DeliveryAddress,
}

#[derive(Debug, Clone, PartialEq)]
pub struct Elf {
    pub name: String,
}

#[derive(Debug, Clone, PartialEq)]
pub struct Toy {
    pub name: String,
}

#[derive(Debug, Clone, PartialEq)]
pub struct DeliveryAddress {
    pub street: String,
    pub city: String,
}

#[derive(Debug, Clone, PartialEq)]
pub struct Dock {
    pub number: u32,
}

#[derive(Debug, Clone, PartialEq)]
pub struct WishLetter {
    pub number: u32,
    pub received_on: NaiveDate,
    pub reader: Elf,
    pub child: Child,
    pub wish: Toy,
    pub status: WishLetterStatus,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum WishLetterStatus {
    Accepted,
}

#[derive(Debug, Clone, PartialEq)]
pub struct ProductionOrder {
    pub number: String,
    pub due_on: NaiveDate,
    pub toy: Toy,
    pub quantity: u32,
    pub covered_letters: Vec<WishLetter>,
    pub maker: Elf,
    pub checker: Elf,
    pub status: ProductionStatus,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum ProductionStatus {
    Done,
}

#[derive(Debug, Clone, PartialEq)]
pub struct Gift {
    pub toy: Toy,
    pub for_child: Child,
}

#[derive(Debug, Clone, PartialEq)]
pub struct Parcel {
    pub reference: String,
    pub weight_kg: f64,
    pub gifts: Vec<Gift>,
}

#[derive(Debug, Clone, PartialEq)]
pub struct Delivery {
    pub slip_number: u32,
    pub date: NaiveDate,
    pub sleigh: u32,
    pub loader: Elf,
    pub parcel: Parcel,
    pub recipient: Child,
    pub dispatched_from: Dock,
    pub status: DeliveryStatus,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum DeliveryStatus {
    Delivered,
}
