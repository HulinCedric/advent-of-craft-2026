package com.christmastown.scheduling

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class FormationGoldenMasterTest {

    private val approvedFile = Path.of("src/test/resources/formation.approved.txt")
    private val receivedFile = Path.of("src/test/resources/formation.received.txt")

    @Test
    fun mainPrintsTheApprovedFormation() {
        val received = runMain()
        val approved = Files.readString(approvedFile).replace("\r\n", "\n")
        if (approved != received) {
            Files.writeString(receivedFile, received)
        } else {
            Files.deleteIfExists(receivedFile)
        }
        assertEquals(approved, received)
    }

    private fun runMain(): String {
        val originalOut = System.out
        val originalLocale = Locale.getDefault()
        val buffer = ByteArrayOutputStream()
        PrintStream(buffer, true, Charsets.UTF_8).use { capture ->
            try {
                Locale.setDefault(Locale.US)
                System.setOut(capture)
                main()
            } finally {
                System.setOut(originalOut)
                Locale.setDefault(originalLocale)
            }
        }
        return buffer.toString(Charsets.UTF_8).replace("\r\n", "\n")
    }
}
