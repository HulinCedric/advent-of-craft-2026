package com.christmastown.loadingbay;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import org.junit.jupiter.api.Test;

class SleighLoadTest {

    private static final int FIVE_REINDEER = 5;

    private static String capture(List<Gift> gifts, int reindeerCount) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            SleighLoad.printLoad(gifts, reindeerCount);
        } finally {
            System.setOut(original);
        }
        return buffer.toString().replace("\r\n", "\n");
    }

    @Test
    void listsEachGiftThenReportsOk() {
        String out = capture(List.of(new Gift("train", 2.5), new Gift("bike", 12)), FIVE_REINDEER);

        assertEquals("train 2.5kg\nbike 12.0kg\nOK 14.5\n", out);
    }

    @Test
    void reportsOverloadAboveTheLimit() {
        String out = capture(List.of(new Gift("piano", 300), new Gift("anvil", 201)), FIVE_REINDEER);

        assertEquals("piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n", out);
    }

    @Test
    void exactlyTheLimitIsStillOk() {
        String out = capture(List.of(new Gift("piano", 500)), FIVE_REINDEER);

        assertEquals("piano 500.0kg\nOK 500.0\n", out);
    }

    @Test
    void theLimitGrowsWithTheTeam() {
        String out = capture(List.of(new Gift("piano", 600)), 9);

        assertEquals("piano 600.0kg\nOK 600.0\n", out);
    }

    @Test
    void aSmallTeamOverloadsSooner() {
        String out = capture(List.of(new Gift("piano", 400)), 3);

        assertEquals("piano 400.0kg\nOVERLOAD\n", out);
    }
}
