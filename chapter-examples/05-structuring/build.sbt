name := "05-structuring"
version := "1.0.0"
scalaVersion := "2.13.14"

val spinalVersion = "1.12.3"
libraryDependencies ++= Seq(
  "com.github.spinalhdl" %% "spinalhdl-core" % spinalVersion,
  "com.github.spinalhdl" %% "spinalhdl-lib" % spinalVersion,
  compilerPlugin("com.github.spinalhdl" %% "spinalhdl-idsl-plugin" % spinalVersion)
)

Compile / scalaSource := baseDirectory.value / "hw" / "spinal"
Compile / run / mainClass := Some("ch05.Generate")
fork := true
Test / test := (Compile / runMain).toTask(" ch05.Check").value
