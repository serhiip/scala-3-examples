ThisBuild / scalaVersion := "3.7.1"
ThisBuild / organization := "io.github.serhiip.examples"
ThisBuild / version      := "0.1.0"

lazy val constellationsVersion = "0.1.1"

lazy val root = (project in file("."))
  .settings(
    name := "scala-3-examples",
    scalacOptions ++= Seq(
      "-deprecation",
      "-feature",
      "-unchecked",
      "-Xmax-inlines:100",
      "-Wunused:all"
    ),
    libraryDependencies ++= Seq(
      "org.typelevel"     %% "cats-core"            % "2.12.0",
      "org.typelevel"     %% "cats-effect"          % "3.6.0",
      "org.typelevel"     %% "log4cats-core"        % "2.7.1",
      "org.typelevel"     %% "log4cats-slf4j"       % "2.7.1",
      "org.typelevel"     %% "otel4s-core"          % "0.12.0",
      "ch.qos.logback"     % "logback-classic"      % "1.5.16",
      "io.github.serhiip" %% "constellations-core"  % constellationsVersion
    )
  )
