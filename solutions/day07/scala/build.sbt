ThisBuild / scalaVersion := "3.7.3"
ThisBuild / version := "1.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "sleigh-loading-bay",
    libraryDependencies += "org.scalameta" %% "munit" % "1.1.1" % Test
  )
