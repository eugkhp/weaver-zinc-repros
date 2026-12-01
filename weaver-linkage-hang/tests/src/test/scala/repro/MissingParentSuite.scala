package repro

import weaver.*

object MissingParentSuite extends SimpleIOSuite with parent.Marker {
  pureTest("never runs: the parent trait is missing at runtime")(success)
}
