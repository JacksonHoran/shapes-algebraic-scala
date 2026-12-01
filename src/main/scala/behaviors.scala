package edu.luc.cs.laufer.cs371.shapes

import higherkindness.droste.*

/**
  * Behaviors of shapes defined as specific ShapeF-algebras.
  * Note the nonrecursive nature of these algebras: each case sees
  * its children already reduced to the carrier type, and `cata`
  * takes care of the recursion.
  */
object behaviors:

  import higherkindness.droste.data.Fix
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
    * Computes the bounding box of a shape. As in project 1a, the carrier
    * is `Shape`, and every result has the form `Location(x, y, Rectangle(w, h))`.
    * This is documented here informally but not enforced by the type system.
    */
  val boundingBox: Algebra[ShapeF, Shape] = Algebra:
    case Rectangle(w, h)   => location(0, 0, rectangle(w, h))
    case Ellipse(w, h)     => location(-w, -h, rectangle(2 * w, 2 * h))
    case Location(x, y, b) =>
      val (bx, by, bw, bh) = unpack(b)
      location(x + bx, y + by, rectangle(bw, bh))
    case Group(bs*) =>
      if bs.isEmpty then location(0, 0, rectangle(0, 0))
      else
        val corners = bs.map { b =>
          val (bx, by, bw, bh) = unpack(b)
          (bx, by, bx + bw, by + bh)
        }
        val minX = corners.map(_._1).min
        val minY = corners.map(_._2).min
        val maxX = corners.map(_._3).max
        val maxY = corners.map(_._4).max
        location(minX, minY, rectangle(maxX - minX, maxY - minY))

  /** Extracts (x, y, width, height) from a bounding box of the form `Location(x, y, Rectangle(w, h))`. */
  private def unpack(b: Shape): (Int, Int, Int, Int) =
    (Fix.un[ShapeF](b): @unchecked) match
      case Location(x, y, r) =>
        (Fix.un[ShapeF](r): @unchecked) match
          case Rectangle(w, h) => (x, y, w, h)

end behaviors
