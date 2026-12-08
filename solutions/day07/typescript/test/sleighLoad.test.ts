import { afterEach, describe, expect, it, vi } from "vitest";
import type { Gift } from "../src/gift";
import { printLoad } from "../src/sleighLoad";

const FIVE_REINDEER = 5;

function capture(gifts: Gift[], reindeerCount: number): string {
  const spy = vi.spyOn(console, "log").mockImplementation(() => {});
  try {
    printLoad(gifts, reindeerCount);
    return spy.mock.calls.map((args) => args.join(" ") + "\n").join("");
  } finally {
    spy.mockRestore();
  }
}

describe("printLoad", () => {
  afterEach(() => vi.restoreAllMocks());

  it("lists each gift then reports OK", () => {
    const out = capture([{ name: "train", kg: 2.5 }, { name: "bike", kg: 12 }], FIVE_REINDEER);

    expect(out).toBe("train 2.5kg\nbike 12.0kg\nOK 14.5\n");
  });

  it("reports overload above the limit", () => {
    const out = capture([{ name: "piano", kg: 300 }, { name: "anvil", kg: 201 }], FIVE_REINDEER);

    expect(out).toBe("piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n");
  });

  it("exactly the limit is still ok", () => {
    const out = capture([{ name: "piano", kg: 500 }], FIVE_REINDEER);

    expect(out).toBe("piano 500.0kg\nOK 500.0\n");
  });

  it("the limit grows with the team", () => {
    const out = capture([{ name: "piano", kg: 600 }], 9);

    expect(out).toBe("piano 600.0kg\nOK 600.0\n");
  });

  it("a small team overloads sooner", () => {
    const out = capture([{ name: "piano", kg: 400 }], 3);

    expect(out).toBe("piano 400.0kg\nOVERLOAD\n");
  });
});
