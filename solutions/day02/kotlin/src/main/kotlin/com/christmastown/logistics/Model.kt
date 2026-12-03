package com.christmastown.logistics

import java.time.LocalDate

data class Child(val name: String, val age: Int, val address: DeliveryAddress)

data class Elf(val name: String)

data class Toy(val name: String)

data class DeliveryAddress(val street: String, val city: String)

data class Dock(val number: Int)

data class WishLetter(
    val number: Int,
    val receivedOn: LocalDate,
    val reader: Elf,
    val child: Child,
    val wish: Toy,
    val status: WishLetterStatus,
)

enum class WishLetterStatus { ACCEPTED }

data class ProductionOrder(
    val number: String,
    val dueOn: LocalDate,
    val toy: Toy,
    val quantity: Int,
    val coveredLetters: List<WishLetter>,
    val maker: Elf,
    val checker: Elf,
    val status: ProductionStatus,
)

enum class ProductionStatus { DONE }

data class Gift(val toy: Toy, val forChild: Child)

data class Parcel(val reference: String, val weightKg: Double, val gifts: List<Gift>)

data class Delivery(
    val slipNumber: Int,
    val date: LocalDate,
    val sleigh: Int,
    val loader: Elf,
    val parcel: Parcel,
    val recipient: Child,
    val dispatchedFrom: Dock,
    val status: DeliveryStatus,
)

enum class DeliveryStatus { DELIVERED }
