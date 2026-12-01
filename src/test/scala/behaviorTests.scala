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

  val bb = scheme.cata(boundingBox)
  property("boundingBoxSimpleRectangle") = Prop { bb(simpleRectangle) == location(0, 0, rectangle(80, 120)) }
  property("boundingBoxSimpleLocation") = Prop { bb(simpleLocation) == location(70, 30, rectangle(80, 120)) }
  property("boundingBoxSimpleEllipse") = Prop { bb(simpleEllipse) == location(-50, -30, rectangle(100, 60)) }
  property("boundingBoxBasicGroup") = Prop { bb(basicGroup) == location(-50, -30, rectangle(100, 70)) }
  property("boundingBoxSimpleGroup") = Prop { bb(simpleGroup) == location(150, 70, rectangle(350, 280)) }
  property("boundingBoxComplexGroup") = Prop { bb(complexGroup) == location(30, 60, rectangle(470, 320)) }

  def sc(factor: Int) = scheme.cata(scale(factor))
  property("scaleSimpleRectangle") = Prop { sc(2)(simpleRectangle) == rectangle(160, 240) }
  property("scaleSimpleEllipse") = Prop { sc(3)(simpleEllipse) == ellipse(150, 90) }
  property("scaleSimpleLocation") = Prop { sc(2)(simpleLocation) == location(140, 60, rectangle(160, 240)) }
  property("scaleBasicGroup") = Prop { sc(2)(basicGroup) == group(ellipse(100, 60), rectangle(40, 80)) }
  property("scaleSimpleGroup") = Prop {
    sc(2)(simpleGroup) == group(
      location(400, 200, ellipse(100, 60)),
      location(800, 600, rectangle(200, 100))
    )
  }
  property("scaleComplexGroup") = Prop {
    sc(2)(complexGroup) ==
      location(100, 200,
        group(
          ellipse(40, 80),
          location(300, 100,
            group(
              rectangle(100, 60),
              rectangle(600, 120),
              location(200, 400, ellipse(100, 60))
            )
          ),
          rectangle(200, 400)
        )
      )
  }
  property("scaleIdentity") = Prop { sc(1)(complexGroup) == complexGroup }

  // the factories reject negative dimensions, as the constructors did in project 1a
  property("negativeRectangleWidth") = Prop { Try(rectangle(-1, 10)).isFailure }
  property("negativeRectangleHeight") = Prop { Try(rectangle(10, -1)).isFailure }
  property("negativeEllipseWidth") = Prop { Try(ellipse(-1, 10)).isFailure }
  property("negativeEllipseHeight") = Prop { Try(ellipse(10, -1)).isFailure }
  property("validRectangle") = Prop { Try(rectangle(80, 120)).isSuccess }
  property("validEllipse") = Prop { Try(ellipse(50, 30)).isSuccess }

end behaviorTests
