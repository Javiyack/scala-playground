name         := "mi-proyecto"
version      := "0.1.0"
scalaVersion := "2.13.6"

val circeVersion = "0.14.1"
val circe        = Seq(
  "io.circe" %% "circe-core",
  "io.circe" %% "circe-generic",
  "io.circe" %% "circe-generic-extras",
  "io.circe" %% "circe-parser"
).map(_ % circeVersion)

libraryDependencies ++= Seq(
  "com.typesafe.slick" %% "slick"           % "3.3.3",
  "com.typesafe.slick" %% "slick-hikaricp"  % "3.3.3", // <-- integración HikariCP
  "com.zaxxer"          % "HikariCP"        % "4.0.3", // <-- pool HikariCP
  "org.postgresql"      % "postgresql"      % "42.5.0",
  "com.typesafe"        % "config"          % "1.4.2",
  "ch.qos.logback"      % "logback-classic" % "1.2.11",
  "org.scanamo"        %% "scanamo"         % "1.0.0-M15",
  "dev.zio"            %% "zio"             % "1.0.15"
) ++ circe

enablePlugins(sbtassembly.AssemblyPlugin)
mainClass in assembly       := Some("MainApp")
assemblyJarName in assembly := "app.jar"
