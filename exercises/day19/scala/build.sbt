scalaVersion := "3.7.4"
name := "control-center"

libraryDependencies ++= Seq(
  "com.lihaoyi" %% "cask" % "0.11.3",
  "org.slf4j" % "slf4j-nop" % "2.0.17" % Runtime,
  "org.scalameta" %% "munit" % "1.2.1" % Test,
  "com.microsoft.playwright" % "playwright" % "1.66.0" % Test
)

run / fork := true
Test / fork := true

// The tests drive a running dashboard: run them every time, even when no Scala file changed.
Test / test := (Test / testFull).value

// Runs the tests the way the pipeline does: GitHub sets CI=true on its runners.
commands += Command.command("ci") { state =>
  val extracted = Project.extract(state)
  val onCi = extracted.appendWithoutSession(Seq(Test / envVars += "CI" -> "true"), state)
  Project.extract(onCi).runTask(Test / testFull, onCi)
  state
}

// The Playwright command line: sbt "playwright install chromium"
addCommandAlias("playwright", "Test / runMain com.microsoft.playwright.CLI")
