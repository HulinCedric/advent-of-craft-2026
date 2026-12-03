# Day 02: Three departments, one train

The classes are plain data: this exercise is not about code, it is about words. Three forms describe the same wooden
train, and every name you pick has to hold in all three.

## Before anything

You were asked for plain-data classes and a `GLOSSARY.md`: for each term, what it means, what it is not, and which
department words it replaces. Here's one glossary entry:

| Term | It means | It is not | Departments' words |
|---|---|---|---|
| **Child** | A person who writes to Santa and receives a gift. | An elf, or the sender of a delivery. | "From" (Letter Office), "Recipient" (Dispatch) |

**One word, one meaning, everywhere.**

## Step 1: List the words before the classes

Read the three forms and write down every label, before any class:

```
Letter Office: Order · Received · Read by · From · Home · Wish · Status
Workshop 3:    Order · Due · Item · Qty · Covers · Made by · Checked by · Status
Dispatch:      Slip · Date · Sleigh · Loaded by · Parcel · Content · Gift · Qty · Recipient · Address · Sender · From · Status
```

*Why:* the clashes are already on the page. `Order` twice, `From` twice, `Status` three times: each one is a question
to answer before it becomes a class.

## Step 2: Two "Order"s

`88231` identifies Mia's wish letter. `88231-B` identifies a production order: a batch of three trains covering three
wish letters. Two things, two names.

```java
public record WishLetter(int number, LocalDate receivedOn, Elf reader, Child child, Toy wish, WishLetterStatus status) {
}
```

```java
public record ProductionOrder(String number, LocalDate dueOn, Toy toy, int quantity, List<WishLetter> coveredLetters,
                              Elf maker, Elf checker, ProductionStatus status) {
}
```

The same decision, in the glossary:

| Term | It means | It is not | Departments' words |
|---|---|---|---|
| **Wish Letter** | The letter in which one child asks for one toy. It has its own number and a status. | A production order. | "Order" (Letter Office), "Covers" entries (Workshop) |
| **Production Order** | A batch of the same toy to build, covering several wish letters. Its quantity is the number of toys to build. | A wish letter. The same number prefix (88231 / 88231-B) does not make them the same thing. | "Order" (Workshop) |

*Why:* a word in two documents is a question, not an answer.

> ⚠️ **Department prefix:** `LetterOrder` / `WorkshopOrder`, or `letteroffice.Order` / `workshop.Order`. The prefix
> names who owns the word, not what it means. The clash is put off, not decided.

*Check:* a clerk types `88231`. Your model must give Mia's wish letter, never the batch `88231-B`.

## Step 3: What is shared

Some things cross all three departments. Mia is the "From" on the letter and the "Recipient" on the slip: one child.
Wren checks in Workshop 3 and loads at Dispatch: one elf, and the role is the field name (`reader`, `maker`,
`checker`, `loader`). The wooden train is one kind of toy, whatever the form calls it.

```java
public record Child(String name, int age, DeliveryAddress address) {
}
```

```java
public record Elf(String name) {
}
```

```java
public record Toy(String name) {
}
```

```java
public record DeliveryAddress(String street, String city) {
}
```

*Why:* think who owns what, and what is shared. A role is not a type.

> Variation: `Maker` or `Checker` types. Accept them only if you can say what they add beyond a field name.

## Step 4: What each department owns

Each department owns its record and its status: the Letter Office its `WishLetter`, Workshop 3 its
`ProductionOrder`, Dispatch its delivery.

The slip describes the delivery. The delivery is what you model:

```java
public record Delivery(int slipNumber, LocalDate date, int sleigh, Elf loader, Parcel parcel, Child recipient,
                       Dock dispatchedFrom, DeliveryStatus status) {
}
```

"The gift fulfills the wish": you need that sentence to tie a toy to one child, so the link is a concept of its own.
The box it travels in is another one.

```java
public record Gift(Toy toy, Child forChild) {
}
```

```java
public record Parcel(String reference, double weightKg, List<Gift> gifts) {
}
```

"From: Dock 6" is a place, not a sender:

```java
public record Dock(int number) {
}
```

Three statuses, three owners, three enums:

```java
public enum WishLetterStatus {
    ACCEPTED
}
```

```java
public enum ProductionStatus {
    DONE
}
```

```java
public enum DeliveryStatus {
    DELIVERED
}
```

The sender is not modelled: it is always Santa, so it is not information. Say so in the glossary.

*Why:* name the thing, not its consequence; and if you need a sentence to tie two concepts together, the link is
probably a concept of its own.

> ⚠️ **One shared `Status`** mixing `ACCEPTED`, `DONE` and `DELIVERED`: three lifecycles with nothing in common.

> Variation: `Gift` merged with `Toy`, if the glossary says so. Fewer classes are fine when every dropped concept has
> a glossary entry.

*Check:* Alberon asks: what is the status of Mia's wish? Answer from your model: "The letter is `ACCEPTED`, the
production order is `DONE`, and the delivery is `DELIVERED`. Which of those did you want to know about?"

## Step 5: Numbers that look related

`88231` and `88231-B`, slip `4412` and parcel `PK-0042`: each one has its own identity (`number`, `slipNumber`,
`reference`). Never derive one from another.

*Why:* looking alike is not being the same thing.

> Variation: a documented link ("a batch is named after the first letter it covers"), if you can say what it means.

## Going further

Got a few more minutes? Ask yourself: should the Letter Office keep saying "Order"?

Each department can keep its own words for what it owns, as long as there is an explicit translation where they
meet. A reference is not a translation: `ProductionOrder.coveredLetters` only shows which letters a batch covers.
The translation answers another question: when the Letter Office sends Workshop 3 an "Order" numbered `88231`, what
must Workshop 3 understand? That the number identifies a letter its batch must cover, not the batch itself. Writing
that rule down where the departments meet is the beginning of bounded contexts.

*Why:* real departments keep their vocabulary. Knowing who owns which word tells you where a translation is needed.

> ⚠️ A department prefix with no translation is not this, it is the trap of step 2.

## You should end up with

Who owns what, and what is shared, in one picture. Each arrow is a sentence that ties two concepts together, and each of those sentences is in the model.

```mermaid
flowchart LR
    subgraph shared [Shared by the three departments]
        Child([Child])
        Elf([Elf])
        Toy([Toy])
        Address([Delivery Address])
    end
    subgraph letters [Letter Office]
        WishLetter["Wish Letter<br/><i>Accepted</i>"]
    end
    subgraph workshop [Workshop 3]
        ProductionOrder["Production Order<br/><i>Done</i>"]
    end
    subgraph dispatch [Dispatch]
        Delivery["Delivery<br/><i>Delivered</i>"]
        Parcel[Parcel]
        Gift[Gift]
        Dock[Dock]
    end
    Child -- writes --> WishLetter
    WishLetter -- asks for --> Toy
    Elf -- reads --> WishLetter
    ProductionOrder -- covers several --> WishLetter
    ProductionOrder -- builds --> Toy
    Elf -- makes, checks --> ProductionOrder
    Gift -- is one --> Toy
    Gift -- for --> Child
    Parcel -- holds --> Gift
    Delivery -- brings --> Parcel
    Delivery -- to --> Child
    Delivery -- leaves from --> Dock
    Elf -- loads --> Delivery
    Child -- lives at --> Address
```

The code, in every stack: [Java](../../solutions/day02/java) · [C#](../../solutions/day02/csharp) · [Kotlin](../../solutions/day02/kotlin) · [TypeScript](../../solutions/day02/typescript) ·
[Python](../../solutions/day02/python) · [Rust](../../solutions/day02/rust) · [Scala](../../solutions/day02/scala).

<details><summary>Compare with the reference solution</summary>

`Child.java`:

```java
package com.christmastown.logistics;

public record Child(String name, int age, DeliveryAddress address) {
}
```

`Delivery.java`:

```java
package com.christmastown.logistics;

import java.time.LocalDate;

public record Delivery(int slipNumber, LocalDate date, int sleigh, Elf loader, Parcel parcel, Child recipient,
                       Dock dispatchedFrom, DeliveryStatus status) {
}
```

`DeliveryAddress.java`:

```java
package com.christmastown.logistics;

public record DeliveryAddress(String street, String city) {
}
```

`DeliveryStatus.java`:

```java
package com.christmastown.logistics;

public enum DeliveryStatus {
    DELIVERED
}
```

`Dock.java`:

```java
package com.christmastown.logistics;

public record Dock(int number) {
}
```

`Elf.java`:

```java
package com.christmastown.logistics;

public record Elf(String name) {
}
```

`Gift.java`:

```java
package com.christmastown.logistics;

public record Gift(Toy toy, Child forChild) {
}
```

`Parcel.java`:

```java
package com.christmastown.logistics;

import java.util.List;

public record Parcel(String reference, double weightKg, List<Gift> gifts) {
}
```

`ProductionOrder.java`:

```java
package com.christmastown.logistics;

import java.time.LocalDate;
import java.util.List;

public record ProductionOrder(String number, LocalDate dueOn, Toy toy, int quantity, List<WishLetter> coveredLetters,
                              Elf maker, Elf checker, ProductionStatus status) {
}
```

`ProductionStatus.java`:

```java
package com.christmastown.logistics;

public enum ProductionStatus {
    DONE
}
```

`Toy.java`:

```java
package com.christmastown.logistics;

public record Toy(String name) {
}
```

`WishLetter.java`:

```java
package com.christmastown.logistics;

import java.time.LocalDate;

public record WishLetter(int number, LocalDate receivedOn, Elf reader, Child child, Toy wish, WishLetterStatus status) {
}
```

`WishLetterStatus.java`:

```java
package com.christmastown.logistics;

public enum WishLetterStatus {
    ACCEPTED
}
```

`GLOSSARY.md`:

```markdown
# Glossary: Xmas Town logistics

One word per concept. When a department uses another word, it is listed in the last column.

| Term | It means | It is not | Departments' words |
|---|---|---|---|
| **Child** | A person who writes to Santa and receives a gift. | An elf, or the sender of a delivery. | "From" (Letter Office), "Recipient" (Dispatch) |
| **Elf** | A person working in Christmas Town. The job they do (reader, maker, checker, loader) is a role on the object they work on, not a type. | A kind of job. | "Read by", "Made by", "Checked by", "Loaded by" |
| **Toy** | A kind of plaything ("wooden train"). | A physical item for one child. | "Wish" (Letter Office), "Item" (Workshop) |
| **Wish Letter** | The letter in which one child asks for one toy. It has its own number and a status. | A production order. | "Order" (Letter Office), "Covers" entries (Workshop) |
| **Production Order** | A batch of the same toy to build, covering several wish letters. Its quantity is the number of toys to build. | A wish letter. The same number prefix (88231 / 88231-B) does not make them the same thing. | "Order" (Workshop) |
| **Gift** | A toy assigned to one child, ready to be shipped. | The kind of toy, or the box it is shipped in. | "Gift" (Dispatch) |
| **Parcel** | The physical box that holds one or more gifts and is loaded on a sleigh. | A gift. | "Parcel" (Dispatch) |
| **Delivery** | The event of bringing one parcel to one child by sleigh on a date. The slip is only its paper. | A parcel. | "Slip" (Dispatch) |
| **Delivery Address** | Where a child lives and where the parcel goes. | The place a parcel leaves from. | "Home" (Letter Office), "Address" (Dispatch) |
| **Dock** | A place in Christmas Town from which parcels are dispatched. | A delivery address. | "From" (Dispatch) |
| **Wish Letter Status**, **Production Status**, **Delivery Status** | Three separate lifecycles. Each one belongs to its own object and has its own values. | One shared "Status". | "Status" (all three) |

Not modeled on purpose: **Sender**. It is always Santa, so it is not information.
```

</details>

## Share your experience

- Which two things did you almost give the same name, and what made you stop?
- Which sentence did you need to tie two concepts together? Did it become a name?
- Where did you disagree with your agent, or with another crafter, on what a word means?

## Recap

If you used an agent, you can assume it was used well if:
- you can explain every glossary entry yourself, without reading it;
- you gave the meaning, and the agent only gave the wording;
- you asked it which words still had two meanings, and checked its answer.

**What to remember**
- A word in two documents is a question, not an answer.
- Name the thing, not its consequence: the slip describes the delivery, and the delivery is what you model.
- Think who owns what, and what is shared.
- If you need a sentence to tie two concepts together, write it down: the link is probably a concept of its own.
