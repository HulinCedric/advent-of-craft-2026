package christmastown.scheduling

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}
import java.util.Locale

class FormationGoldenMasterSuite extends munit.FunSuite:

  private val approvedFile = Path.of("src/test/resources/formation.approved.txt")
  private val receivedFile = Path.of("src/test/resources/formation.received.txt")

  test("main prints the approved formation") {
    val received = runMain()
    val approved = Files.readString(approvedFile, StandardCharsets.UTF_8).replace("\r\n", "\n")
    if approved != received then Files.writeString(receivedFile, received, StandardCharsets.UTF_8)
    else Files.deleteIfExists(receivedFile)
    assertEquals(received, approved)
  }

  private def runMain(): String =
    val originalLocale = Locale.getDefault
    val buffer = ByteArrayOutputStream()
    try
      Locale.setDefault(Locale.US)
      Console.withOut(buffer)(Main.main(Array.empty))
    finally Locale.setDefault(originalLocale)
    buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n")
