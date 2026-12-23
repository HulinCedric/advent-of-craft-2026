ThisBuild / scalaVersion := "3.10.1"
ThisBuild / version := "1.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "water-network",
    Compile / mainClass := Some("town.xmas.water.simulation.winterSimulation"),
    libraryDependencies ++= Seq(
      "org.scalameta" %% "munit" % "1.3.7" % Test,
      "org.scalameta" %% "munit-scalacheck" % "1.3.1" % Test
    )
  )
