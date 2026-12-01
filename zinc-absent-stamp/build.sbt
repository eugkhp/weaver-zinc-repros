import sbt.internal.inc.{ Analysis, MixedAnalyzingCompiler, Stamp }
import xsbti.compile.AnalysisContents

scalaVersion := "3.3.9"

lazy val markAbsent =
  taskKey[Unit]("Record Good$.class as absent in the analysis and delete it")

// Leaves the state Zinc writes when it cannot read a product it just compiled:
// the analysis stamps the class file "absent", and the file is gone.
markAbsent := Def.uncached {
  val store = MixedAnalyzingCompiler.staticCachedStore(
    analysisFile = (Compile / compileAnalysisFile).value.toPath,
    useTextAnalysis = false,
    cacheLast = false
  )
  val contents = store.get().get()
  val analysis = contents.getAnalysis.asInstanceOf[Analysis]
  val good = analysis.stamps.allProducts.find(_.id.endsWith("/Good$.class")).get
  val stamps = analysis.stamps.markProduct(good, Stamp.fromString("absent"))
  store.set(AnalysisContents.create(analysis.copy(stamps = stamps), contents.getMiniSetup))
  java.nio.file.Files.delete(fileConverter.value.toPath(good))
  val log = streams.value.log
  log.info(s"zinc-core: ${classOf[Analysis].getProtectionDomain.getCodeSource.getLocation}")
  log.info(s"${good.id} is now absent in the analysis and on disk")
}
