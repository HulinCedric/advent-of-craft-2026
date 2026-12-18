package town

import java.nio.file.Path

enum Trace:
  case Off, On, RetainOnFailure

object PlaywrightConfig:
  val trace: Trace = Trace.Off
  val outputDir: Path = Path.of("target", "test-results")
