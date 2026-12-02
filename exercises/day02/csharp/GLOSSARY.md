# Glossary

One name per concept, one concept per name, for the whole of Xmas Town. Each term says what it means, what it is
not, and which department words it replaces: LO is the Letter Office, W3 is Workshop 3, D is Dispatch.

Banned words, because each one meant different things in different departments: **Order**, **Status** alone,
**Qty**, **From**, **Item**, **Date** alone.

## Across the town

The words every department uses for the same thing.

### Child

The child who writes to Santa. Has a name, an age and an address.

No form gives a child a number, so a child is only known by name, age and address. Their age changes every year:
telling that two letters come from the same child stays an open question for Alberon.

- Example: Mia, 7.
- Not: a recipient in general. Only children write letters and receive gifts.
- Replaces: From (LO), Recipient (D).

### Address

Where a child lives, and so where their parcel goes.

- Example: 14 Linnu tee, Tallinn.
- Not: a dock. A dock is where a parcel leaves from.
- Replaces: Home (LO), Address (D).

### Elf

Someone who works in Xmas Town. The same elf can play several roles: Wren checks the trains in Workshop 3 and loads
the sleigh at Dispatch.

- Examples: Juniper, Pip, Wren.
- Not: a role. Roles are what an elf did: read a letter, made or checked a build batch, loaded a sleigh.
- Replaces: the names behind Read by (LO), Made by and Checked by (W3), Loaded by (D).

### Toy

A kind of toy, the way a child asks for it and the way a workshop builds it.

- Example: wooden train.
- Not: one physical toy. One physical toy for one child is a gift.
- Replaces: the toy named in Wish (LO), Item (W3), and in Content (D).

## Letter Office

The Letter Office reads the children's letters and decides on their wishes.

### Letter

What a child sends to Santa. A letter holds exactly one wish: a child who wants two toys writes two letters.

- Identified by its **letter number**: 88231. A clerk who types 88231 gets Mia's letter, and so Mia's wish.
- Received on 2 Nov, read by Juniper.
- Not: a build batch. 88231-B is a build batch number, not a letter number.
- Replaces: Order (LO).

### Wish

The toy a child asks for in a letter. A wish is identified by the number of its letter, since a letter holds one wish.

- Example: Mia wishes for a wooden train.
- Not: the toy that gets built. That is a gift.
- Replaces: Wish (LO).

### Wish status

Where the Letter Office stands on a wish.

- Example: Accepted.
- Not: the build batch status or the parcel status.
- Replaces: Status (LO).

## Workshop 3

Workshop 3 builds toys, in batches, for the wishes the Letter Office accepted.

### Build batch

The work a workshop does to build toys of one kind for several wishes at once. A build batch builds one toy per
wish, so it builds as many toys as it has wishes.

- Identified by its **build batch number**: 88231-B. It looks like a letter number, but it is not one.
- Example: 3 wooden trains, due on 15 Dec, for the wishes in letters 88231, 88307 and 88412, made by Pip, checked
  by Wren.
- Not: a letter, nor a wish.
- Replaces: Order (W3), Covers (W3). The number of wishes it builds for replaces Qty (W3).

### Build batch status

Where Workshop 3 stands on a build batch.

- Example: Done.
- Not: the wish status or the parcel status.
- Replaces: Status (W3).

## Dispatch

Dispatch packs the gifts into parcels, loads them onto sleighs and delivers them to the children.

### Gift

One toy, built for one child, to grant the wish in one letter.

- Example: Gift for Mia, a wooden train, for the wish in letter 88231.
- Not: a kind of toy.
- Replaces: Content (D).

### Parcel

What gets delivered to a child: one or more gifts, packed together, sent by a sender from a dock. A parcel goes to
its child's address.

- Identified by its **parcel number**: PK-0042.
- Example: 1.2 kg, one gift for Mia, sent by Santa from Dock 6.
- Not: the sleigh load it travels in.
- Replaces: Parcel (D). The number of gifts it holds replaces Qty (D).

### Sender

Who the gifts come from, as written on a parcel.

- Example: Santa.
- Not: an elf, nor the dock the parcel leaves from.
- Replaces: Sender (D).

### Dock

The place in Xmas Town a parcel leaves from.

- Example: Dock 6.
- Not: the sender of the parcel.
- Replaces: From (D).

### Parcel status

Where Dispatch stands on a parcel.

- Example: Delivered.
- Not: the wish status or the build batch status.
- Replaces: Status (D).

### Sleigh load

The parcels an elf loads onto a sleigh on a given day.

- Identified by its **sleigh load number**: 4412.
- Example: loaded on 24 Dec onto Sleigh 3 by Wren.
- Not: a parcel.
- Replaces: Slip (D). Its loading day replaces Date (D).

### Sleigh

A sleigh that carries parcels.

- Example: Sleigh 3.
- Replaces: Sleigh (D).

## Alberon's questions

- **A clerk types 88231. What do they get?** Mia's letter, and with it her wish for a wooden train. 88231-B is a
  build batch number, a different kind of number.
- **How many trains did Workshop 3 build, and for how many children?** Build batch 88231-B built 3 wooden trains for
  the wishes in 3 letters. A child can write more than one letter, so these are the wishes of 1 to 3 children: the
  letters say which.
- **What is the status of Mia's wish?** Each department owns its own status. Her wish is Accepted by the Letter
  Office, the build batch for it is Done in Workshop 3, and the parcel holding her gift is Delivered by Dispatch.
  Her wish is granted when the parcel holding its gift is delivered.
