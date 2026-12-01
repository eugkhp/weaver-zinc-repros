ThisBuild / scalaVersion := "3.3.9"

val weaverVersion = sys.props.getOrElse("weaver.version", "0.13.0")

lazy val parent = project

lazy val tests = project
  .dependsOn(parent)
  .settings(
    libraryDependencies ++= Seq(
      "org.typelevel" %% "weaver-cats" % weaverVersion % Test,
      "org.typelevel" %% "cats-effect" % "3.7.1" % Test
    ),
    Test / fork := true,
    // The suite compiles against `parent`, but its test JVM runs without it.
    Test / fullClasspath := {
      val parentClasses = (parent / Compile / classDirectory).value
      (Test / fullClasspath).value.filterNot(_.data == parentClasses)
    }
  )
