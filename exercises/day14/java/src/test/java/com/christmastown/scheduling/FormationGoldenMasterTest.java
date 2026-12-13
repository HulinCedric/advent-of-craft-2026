package com.christmastown.scheduling;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormationGoldenMasterTest {

    private static final Path APPROVED = Path.of("src/test/resources/formation.approved.txt");
    private static final Path RECEIVED = Path.of("src/test/resources/formation.received.txt");

    @Test
    void main_prints_the_approved_formation() throws Exception {
        String received = runMain();
        String approved = Files.readString(APPROVED, StandardCharsets.UTF_8).replace("\r\n", "\n");

        if (!approved.equals(received)) {
            Files.writeString(RECEIVED, received, StandardCharsets.UTF_8);
        } else {
            Files.deleteIfExists(RECEIVED);
        }
        assertEquals(approved, received);
    }

    private static String runMain() {
        PrintStream originalOut = System.out;
        Locale originalLocale = Locale.getDefault();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            Locale.setDefault(Locale.US);
            System.setOut(capture);
            Main.main(new String[0]);
        } finally {
            System.setOut(originalOut);
            Locale.setDefault(originalLocale);
        }
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
