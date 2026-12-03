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
