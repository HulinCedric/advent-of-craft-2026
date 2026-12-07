// ############################################################################
// #####  DO NOT TOUCH THIS FILE.   DO NOT EDIT IT.   DO NOT "FIX" IT.    #####
// #####  IT IS NOT THE PROBLEM.  IT IS THE JUDGE.                        #####
// #####  Same scenarios as acceptance.sh, written by Alberon's team.     #####
// #####  Black box: it only runs the ration program and compares what   #####
// #####  comes out. It explains nothing.                                #####
// ############################################################################
package com.christmastown.water;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WhipAcceptanceTests {

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "S01, 3.0,   Pip,    1800",
            "S02, 4.5,   Nutmeg, 1800",
            "S03, 2.0,   Tinsel, 1800",
            "S04, 3.0,   Jingle, 1800",
            "S05, 3.0,   Pip,    600",
            "S06, 1.5,   Pip,    300",
            "S07, 2.2,   Nutmeg, 300",
            "S08, 1.5,   Pip,    60",
            "S09, 1.5,   Pip,    0",
            "S10, 1.5,   Tinsel, 300",
            "S11, 3.0,   Ember,  100",
            "S12, 4.5,   Cinder, 100",
            "S13, 3.7,   Holly,  250",
            "S14, 2.9,   Sprig,  299",
            "S15, 2.0,   Clove,  200",
            "S16, ERROR, Pip,    -5",
            "S17, ERROR, Grinch, 1000",
    })
    void scenario(String id, String expected, String elf, String stock) throws Exception {
        var buffer = new ByteArrayOutputStream();
        RationCli.run(new String[] {elf, stock}, new PrintStream(buffer, true, StandardCharsets.UTF_8));
        String actual = buffer.toString(StandardCharsets.UTF_8).split("\n")[0];

        String message = id + "  input: " + elf + " " + stock + "  expected: " + expected + "  actual: " + actual;
        if (expected.equals("ERROR")) {
            assertTrue(actual.startsWith("ERROR"), message);
        } else {
            assertTrue(actual.equals(expected), message);
        }
    }
}
