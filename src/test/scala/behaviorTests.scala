package edu.luc.cs.laufer.cs371.shapes

import higherkindness.droste.*
import org.scalacheck.{Prop, Properties}

import scala.util.Try

object behaviorTests extends Properties("behaviorTests"):

  import behaviors.*
  import fixtures.*
  import structures.Shape.*

  val si = scheme.cata(size)
  property("sizeSimpleRectangle") = Prop { si(simpleRectangle) == 1 }
  property("sizeSimpleLocation") = Prop { si(simpleLocation) == 1 }
  property("sizeSimpleEllipse") = Prop { si(simpleEllipse) == 1 }
  property("sizeBasicGroup") = Prop { si(basicGroup) == 2 }
  property("sizeSimpleGroup") = Prop { si(simpleGroup) == 2 }
  property("sizeComplexGroup") = Prop { si(complexGroup) == 5 }

  val de = scheme.cata(depth)
  property("depthSimpleRectangle") = Prop { de(simpleRectangle) == 1 }
  property("depthSimpleLocation") = Prop { de(simpleLocation) == 2 }
  property("depthSimpleEllipse") = Prop { de(simpleEllipse) == 1 }
  property("depthBasicGroup") = Prop { de(basicGroup) == 2 }
  property("depthSimpleGroup") = Prop { de(simpleGroup) == 3 }
  property("depthComplexGroup") = Prop { de(complexGroup) == 6 }

  // the factories reject negative dimensions, as the constructors did in project 1a
  property("negativeRectangleWidth") = Prop { Try(rectangle(-1, 10)).isFailure }
  property("negativeRectangleHeight") = Prop { Try(rectangle(10, -1)).isFailure }
  property("negativeEllipseWidth") = Prop { Try(ellipse(-1, 10)).isFailure }
  property("negativeEllipseHeight") = Prop { Try(ellipse(10, -1)).isFailure }
  property("validRectangle") = Prop { Try(rectangle(80, 120)).isSuccess }
  property("validEllipse") = Prop { Try(ellipse(50, 30)).isSuccess }

end behaviorTests
