import { Decimal } from "decimal.js";
import { expect, test } from "vitest";
import { AllocationDecision, CreditBureau, type CraftAllocationRequest } from "../src/creditBureau";

const bureau = new CreditBureau();
const goodRecord: CraftAllocationRequest = {
    elfName: "Jingle",
    project: "Deluxe Train Set",
    requestedBudget: new Decimal(400),
    yearsOfService: 12,
    deliveredProjectsLastYear: 8,
    lateDeliveriesLastYear: 1,
};

test("should approve when elf has good record", () => {
    const decision = bureau.evaluate(goodRecord);

    expect(decision.result).toBe("approved");
});

test("should return full budget when approved", () => {
    const decision = bureau.evaluate(goodRecord);

    expect(decision.approvedBudget.eq(400)).toBe(true);
});

test("should partially approve when medium risk and budget too high", () => {
    const decision = bureau.evaluate({
        elfName: "Tinker",
        project: "Robotic Reindeer",
        requestedBudget: new Decimal(350),
        yearsOfService: 3,
        deliveredProjectsLastYear: 6,
        lateDeliveriesLastYear: 2,
    });

    expect(decision.result).toBe("partial");
    expect(decision.approvedBudget.eq(200)).toBe(true);
});

test("should reject when elf has poor record", () => {
    const decision = bureau.evaluate({
        elfName: "Grumble",
        project: "Experimental Snow Globe",
        requestedBudget: new Decimal(300),
        yearsOfService: 1,
        deliveredProjectsLastYear: 2,
        lateDeliveriesLastYear: 2,
    });

    expect(decision.result).toBe("rejected");
    expect(decision.approvedBudget.eq(0)).toBe(true);
});

test("should reject when elf delivered nothing", () => {
    const decision = bureau.evaluate({
        elfName: "Grumble",
        project: "Experimental Snow Globe",
        requestedBudget: new Decimal(100),
        yearsOfService: 2,
        deliveredProjectsLastYear: 0,
        lateDeliveriesLastYear: 0,
    });

    expect(decision.result).toBe("rejected");
});

const rehiredElf = (yearsOfService: number): CraftAllocationRequest => ({
    elfName: "Sprocket",
    project: "Clockwork Nutcracker",
    requestedBudget: new Decimal(400),
    yearsOfService,
    deliveredProjectsLastYear: 8,
    lateDeliveriesLastYear: 1,
});

const mediumRiskElf = (requestedBudget: number): CraftAllocationRequest => ({
    elfName: "Tinker",
    project: "Robotic Reindeer",
    requestedBudget: new Decimal(requestedBudget),
    yearsOfService: 3,
    deliveredProjectsLastYear: 6,
    lateDeliveriesLastYear: 2,
});

test("should reject rehired elf on probation whatever their old record", () => {
    const decision = bureau.evaluate(rehiredElf(0));

    expect(decision.result).toBe("rejected");
    expect(decision.approvedBudget.eq(0)).toBe(true);
});

test("should tell rehired elf they are on probation", () => {
    const decision = bureau.evaluate(rehiredElf(0));

    expect(decision).toEqual(
        AllocationDecision.of("rejected", new Decimal(0), "On probation: less than one year of service"),
    );
});

test("should tell medium risk elf their budget was capped", () => {
    const decision = bureau.evaluate(mediumRiskElf(350));

    expect(decision).toEqual(
        AllocationDecision.of("partial", new Decimal(200), "Accepted but at medium risk, budget capped at 200"),
    );
});

test("should tell medium risk elf their cap even when request fits under it", () => {
    const decision = bureau.evaluate(mediumRiskElf(150));

    expect(decision).toEqual(
        AllocationDecision.of("approved", new Decimal(150), "Accepted but at medium risk, budget capped at 200"),
    );
});

test("should not put elf on probation after one year of service", () => {
    const decision = bureau.evaluate(rehiredElf(1));

    expect(decision).toEqual(AllocationDecision.of("approved", new Decimal(400)));
});
