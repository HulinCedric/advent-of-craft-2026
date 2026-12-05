scalaVersion := "3.7.4"
name := "workshop-water"

// The Bash judge starts a fresh CLI for each scenario. Compile once with sbt.
lazy val prepareCli = taskKey[Unit]("Compile the CLI and save its runtime classpath")
prepareCli := Def.uncached {
  given xsbti.FileConverter = fileConverter.value
  val classpath = (Runtime / fullClasspath).value.files
  IO.write(baseDirectory.value / "target" / "ration.classpath", classpath.mkString(java.io.File.pathSeparator))
}

libraryDependencies += "org.scalameta" %% "munit" % "1.2.1" % Test
