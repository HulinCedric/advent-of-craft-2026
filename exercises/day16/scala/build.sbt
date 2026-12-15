ThisBuild / scalaVersion := "3.10.1"
ThisBuild / version := "1.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "elf-payroll",
    libraryDependencies ++= Seq(
      "org.scalameta" %% "munit" % "1.3.6" % Test,
      "io.cucumber" %% "cucumber-scala" % "8.39.8" % Test,
      "io.cucumber" % "cucumber-junit" % "7.27.2" % Test,
      "com.github.sbt" % "junit-interface" % "0.13.3" % Test
    )
  )
