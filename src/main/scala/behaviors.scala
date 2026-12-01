package edu.luc.cs.laufer.cs371.shapes

import higherkindness.droste.*

/**
  * Behaviors of shapes defined as specific ShapeF-algebras.
  * Note the nonrecursive nature of these algebras: each case sees
  * its children already reduced to the carrier type, and `cata`
  * takes care of the recursion.
  */
object behaviors:

  import structures.{Shape, ShapeF}
  import ShapeF.*
  import Shape.{ellipse, group, location, rectangle}

  /** Counts the number of concrete leaf shapes (rectangles and ellipses). */
  val size: Algebra[ShapeF, Int] = Algebra:
    case Rectangle(_, _)   => 1
    case Ellipse(_, _)     => 1
    case Location(_, _, s) => s
    case Group(ss*)        => ss.sum

  /** Computes the depth (height) of a shape tree. */
  val depth: Algebra[ShapeF, Int] = Algebra:
    case Rectangle(_, _)   => 1
    case Ellipse(_, _)     => 1
    case Location(_, _, s) => 1 + s
    case Group(ss*)        => 1 + ss.maxOption.getOrElse(0)

  /**
    * Scales the dimensions and positions of a shape by the given factor.
    * The carrier is `Shape` itself: each case rebuilds its node
    * from children that have already been scaled.
    */
  def scale(factor: Int): Algebra[ShapeF, Shape] = Algebra:
    case Rectangle(w, h)   => rectangle(w * factor, h * factor)
    case Ellipse(w, h)     => ellipse(w * factor, h * factor)
    case Location(x, y, s) => location(x * factor, y * factor, s)
    case Group(ss*)        => group(ss*)

  /**
    * The result type of `boundingBox`: exactly a `Location` whose child is
    * exactly a `Rectangle`. In project 1a this was an informal convention on
    * top of the result type `Shape`; here the type system enforces it.
    * Like `Some(Some(None))` vs. `Some(None)`, the nesting is part of the type,
    * so this is a nonrecursive two-level `ShapeF` value, not a `Fix[ShapeF]`.
    */
  type BoundingBox = Location[Rectangle]

  /** Creates a bounding box. `new` keeps the precise case types (`apply` would widen them to `ShapeF`). */
  def box(x: Int, y: Int, width: Int, height: Int): BoundingBox =
    new Location(x, y, new Rectangle(width, height))

  /** Computes the bounding box of a shape; no runtime checks or `@unchecked` patterns needed. */
  val boundingBox: Algebra[ShapeF, BoundingBox] = Algebra:
    case Rectangle(w, h)   => box(0, 0, w, h)
    case Ellipse(w, h)     => box(-w, -h, 2 * w, 2 * h)
    case Location(x, y, b) => box(x + b.x, y + b.y, b.shape.width, b.shape.height)
    case Group(bs*) =>
      if bs.isEmpty then box(0, 0, 0, 0)
      else
        val minX = bs.map(_.x).min
        val minY = bs.map(_.y).min
        val maxX = bs.map(b => b.x + b.shape.width).max
        val maxY = bs.map(b => b.y + b.shape.height).max
        box(minX, minY, maxX - minX, maxY - minY)

end behaviors
