name := "shapes-algebraic-scala"

version := "0.6"

libraryDependencies ++= Seq(
  "io.higherkindness" %% "droste-core"     % "0.10.0",
  "io.chrisdavenport" %% "cats-scalacheck" % "0.3.2"  % Test,
  "org.typelevel"     %% "cats-laws"       % "2.13.0" % Test
)

enablePlugins(ScraiPlugin)
