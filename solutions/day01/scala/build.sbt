scalaVersion := "3.7.4"

name := "gift-allocation"

libraryDependencies ++= Seq(
  "org.scalameta" %% "munit" % "1.2.1" % Test,
  "com.approvaltests" % "approvaltests" % "31.0.0" % Test
)
