package edu.luc.cs.laufer.cs371.shapes

import cats.implicits.*
import cats.kernel.laws.discipline.EqTests
import cats.laws.discipline.{FunctorTests, TraverseTests}
import org.scalacheck.cats.implicits.*
import org.scalacheck.{Arbitrary, Cogen, Gen, Prop, Properties}

object lawTests extends Properties("lawTests"):

  import structures.*, ShapeF.*, Shape.*

  property("equals1") = Prop { (Rectangle(3, 4): ShapeF[Nothing]) == Rectangle(3, 4) }
  property("equals2") = Prop { rectangle(3, 4) == rectangle(3, 4) }
  property("equals3") = Prop { group(ellipse(1, 2), rectangle(3, 4)) == group(ellipse(1, 2), rectangle(3, 4)) }
  property("notEquals") = Prop { location(1, 2, rectangle(3, 4)) != location(2, 1, rectangle(3, 4)) }

  property("toString1") = Prop { Location(1, 2, Rectangle(3, 4)).toString == "Location(1,2,Rectangle(3,4))" }
  property("toString2") = Prop { location(1, 2, rectangle(3, 4)).toString == "Location(1,2,Rectangle(3,4))" }

  // generators for one layer of ShapeF, with children drawn from g
  val genDim = Gen.choose(0, 1000)
  val genPos = Gen.choose(-1000, 1000)
  def genRectangle = (genDim, genDim).mapN(Rectangle(_, _))
  def genEllipse = (genDim, genDim).mapN(Ellipse(_, _))
  def genLocation[A](g: Gen[A]) = (genPos, genPos, g).mapN(Location(_, _, _))
  def genGroup[A](g: Gen[A]) = Gen.choose(0, 4).flatMap(Gen.listOfN(_, g)).map(Group(_*))

  given [A](using Arbitrary[A]): Arbitrary[ShapeF[A]] = Arbitrary:
    val g = Arbitrary.arbitrary[A]
    Gen.oneOf(genRectangle, genEllipse, genLocation(g), genGroup(g))

  // needed by the Eq laws to generate functions over ShapeF values
  given [A](using Cogen[A]): Cogen[ShapeF[A]] = Cogen[String].contramap(_.toString)

  include(EqTests[ShapeF[Int]].eqv.all, "equalShapeFInt.")
  include(EqTests[ShapeF[ShapeF[Int]]].eqv.all, "equalShapeF2Int.")

  include(FunctorTests[ShapeF](using structures.shapeFFunctor).functor[Int, Int, Int].all, "functor.")
  include(TraverseTests[ShapeF](using structures.shapeFTraverse).traverse[Int, Int, Int, Int, Option, Option].all, "traverse.")

end lawTests
