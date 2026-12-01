package edu.luc.cs.laufer.cs371.shapes

import higherkindness.droste.*

/**
  * Behaviors of shapes defined as specific ShapeF-algebras.
  * Note the nonrecursive nature of these algebras: each case sees
  * its children already reduced to the carrier type, and `cata`
  * takes care of the recursion.
  */
object behaviors:

  import structures.ShapeF
  import ShapeF.*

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

end behaviors
