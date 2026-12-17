ThisBuild / scalaVersion := "3.10.1"
ThisBuild / version := "1.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "chimney-registry",
    libraryDependencies ++= Seq(
      "org.xerial" % "sqlite-jdbc" % "3.54.1.0",
      "org.scalameta" %% "munit" % "1.3.6" % Test
    ),
    Compile / run / mainClass := Some("com.christmastown.registry.Registry"),
    fork := true,
    javaOptions += "--enable-native-access=ALL-UNNAMED",
    Test / parallelExecution := false,
    Test / javaOptions += {
      val converter = fileConverter.value
      val classpath = (Runtime / fullClasspath).value.map(entry => converter.toPath(entry.data))
      "-Dregistry.classpath=" + classpath.mkString(java.io.File.pathSeparator)
    }
  )
