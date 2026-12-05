// ############################################################################
// #####  DO NOT TOUCH THIS FILE.   DO NOT EDIT IT.   DO NOT "FIX" IT.    #####
// #####  IT IS NOT THE PROBLEM.  IT IS THE JUDGE.                        #####
// #####  Same scenarios as acceptance.sh, written by Alberon's team.     #####
// #####  Black box: it only runs the ration program and compares what   #####
// #####  comes out. It explains nothing.                                #####
// ############################################################################
import { describe, expect, test } from "vitest";
import { runRation } from "../src/rationCli.js";

describe("WhipAcceptanceTests", () => {
  test.each([
    ["S01", "3.0", "Pip", "1800"],
    ["S02", "4.5", "Nutmeg", "1800"],
    ["S03", "2.0", "Tinsel", "1800"],
    ["S04", "3.0", "Jingle", "1800"],
    ["S05", "3.0", "Pip", "600"],
    ["S06", "1.5", "Pip", "300"],
    ["S07", "2.2", "Nutmeg", "300"],
    ["S08", "1.5", "Pip", "60"],
    ["S09", "1.5", "Pip", "0"],
    ["S10", "1.5", "Tinsel", "300"],
    ["S11", "3.0", "Ember", "100"],
    ["S12", "4.5", "Cinder", "100"],
    ["S13", "3.7", "Holly", "250"],
    ["S14", "2.9", "Sprig", "299"],
    ["S15", "2.0", "Clove", "200"],
    ["S16", "ERROR", "Pip", "-5"],
    ["S17", "ERROR", "Grinch", "1000"],
  ])("%s", (id, expected, elf, stock) => {
    const lines: string[] = [];
    runRation([elf, stock], line => lines.push(line));
    const actual = lines[0] ?? "";

    const message = `${id}  input: ${elf} ${stock}  expected: ${expected}  actual: ${actual}`;
    if (expected === "ERROR") expect(actual.startsWith("ERROR"), message).toBe(true);
    else expect(actual === expected, message).toBe(true);
  });
});
