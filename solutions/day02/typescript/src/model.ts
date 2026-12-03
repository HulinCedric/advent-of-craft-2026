export type Child = { name: string; age: number; address: DeliveryAddress };

export type Elf = { name: string };

export type Toy = { name: string };

export type DeliveryAddress = { street: string; city: string };

export type Dock = { number: number };

export type WishLetter = {
  number: number;
  receivedOn: Date;
  reader: Elf;
  child: Child;
  wish: Toy;
  status: WishLetterStatus;
};

export type WishLetterStatus = "accepted";

export type ProductionOrder = {
  number: string;
  dueOn: Date;
  toy: Toy;
  quantity: number;
  coveredLetters: WishLetter[];
  maker: Elf;
  checker: Elf;
  status: ProductionStatus;
};

export type ProductionStatus = "done";

export type Gift = { toy: Toy; forChild: Child };

export type Parcel = { reference: string; weightKg: number; gifts: Gift[] };

export type Delivery = {
  slipNumber: number;
  date: Date;
  sleigh: number;
  loader: Elf;
  parcel: Parcel;
  recipient: Child;
  dispatchedFrom: Dock;
  status: DeliveryStatus;
};

export type DeliveryStatus = "delivered";
