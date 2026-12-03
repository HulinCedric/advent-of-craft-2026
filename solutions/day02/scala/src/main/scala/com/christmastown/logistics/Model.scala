package com.christmastown.logistics

import java.time.LocalDate

final case class Child(name: String, age: Int, address: DeliveryAddress)

final case class Elf(name: String)

final case class Toy(name: String)

final case class DeliveryAddress(street: String, city: String)

final case class Dock(number: Int)

final case class WishLetter(
    number: Int,
    receivedOn: LocalDate,
    reader: Elf,
    child: Child,
    wish: Toy,
    status: WishLetterStatus
)

enum WishLetterStatus:
  case Accepted

final case class ProductionOrder(
    number: String,
    dueOn: LocalDate,
    toy: Toy,
    quantity: Int,
    coveredLetters: List[WishLetter],
    maker: Elf,
    checker: Elf,
    status: ProductionStatus
)

enum ProductionStatus:
  case Done

final case class Gift(toy: Toy, forChild: Child)

final case class Parcel(reference: String, weightKg: Double, gifts: List[Gift])

final case class Delivery(
    slipNumber: Int,
    date: LocalDate,
    sleigh: Int,
    loader: Elf,
    parcel: Parcel,
    recipient: Child,
    dispatchedFrom: Dock,
    status: DeliveryStatus
)

enum DeliveryStatus:
  case Delivered
