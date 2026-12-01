package edu.luc.cs.laufer.cs371.shapes

import cats.{Applicative, Eq, Functor, Show, Traverse}
import higherkindness.droste.data.Fix
import higherkindness.droste.util.DefaultTraverse

/**
  * In this project, we represent shapes as trees
  * (initial algebra for the endofunctor defined below).
  */
object structures:

  /**
    * Endofunctor for (nongeneric) F-algebra in the category of Scala types.
    * `A` is not a generic item type of the resulting algebraic data type;
    * it marks the positions of the child shapes. Once we form `Shape` as the
    * least fixpoint of `ShapeF`, `A` goes away.
    *
    * data ShapeF[A] = Rectangle(w, h) | Ellipse(w, h) | Location(x, y, A) | Group(A*)
    *
    * @tparam A argument of the endofunctor
    */
  enum ShapeF[+A] derives CanEqual:
    case Rectangle(width: Int, height: Int) extends ShapeF[Nothing]
    case Ellipse(width: Int, height: Int) extends ShapeF[Nothing]
    case Location(x: Int, y: Int, shape: A)
    case Group(shapes: A*)

  import ShapeF.*

  /**
    * Declares `ShapeF` as an instance of typeclass `Functor` in Cats
    * by defining `map`: apply `f` to every child position, leave leaves as is.
    */
  given shapeFFunctor: Functor[ShapeF] = new Functor[ShapeF]:
    override def map[A, B](fa: ShapeF[A])(f: A => B): ShapeF[B] = fa match
      case r @ Rectangle(_, _)   => r
      case e @ Ellipse(_, _)     => e
      case Location(x, y, shape) => Location(x, y, f(shape))
      case Group(shapes*)        => Group(shapes.map(f)*)
  // end Functor[ShapeF]

  /**
    * Declares `ShapeF` as an instance of typeclass `Traverse` in Cats
    * by defining `traverse`, a generalization of `map` that threads an
    * applicative effect `G` through the children (left to right).
    * `DefaultTraverse` derives `map`, `foldLeft`, and `foldRight` from it.
    */
  given shapeFTraverse: Traverse[ShapeF] = new DefaultTraverse[ShapeF]:
    import cats.syntax.all.*
    override def traverse[G[_]: Applicative, A, B](fa: ShapeF[A])(f: A => G[B]): G[ShapeF[B]] = fa match
      case r @ Rectangle(_, _)   => r.pure[G]
      case e @ Ellipse(_, _)     => e.pure[G]
      case Location(x, y, shape) => f(shape).map(Location(x, y, _))
      case Group(shapes*)        => shapes.toList.traverse(f).map(Group(_*))
  // end Traverse[ShapeF]

  given shapeFEqual[T](using Eq[T]): Eq[ShapeF[T]] = Eq.fromUniversalEquals

  given shapeFShow[T](using Show[T]): Show[ShapeF[T]] = Show.fromToString

  /** Least fixpoint of `ShapeF` as carrier object for the initial algebra. */
  type Shape = Fix[ShapeF]

  /** Enable typesafe equality for `Shape`. */
  given CanEqual[Shape, Shape] = CanEqual.derived

  /** Factory for creating Shape instances. */
  object Shape:
    def rectangle(width: Int, height: Int): Shape =
      require(width >= 0 && height >= 0, s"Rectangle dimensions must be nonnegative: ($width, $height)")
      Fix(Rectangle(width, height))

    def ellipse(width: Int, height: Int): Shape =
      require(width >= 0 && height >= 0, s"Ellipse dimensions must be nonnegative: ($width, $height)")
      Fix(Ellipse(width, height))

    def location(x: Int, y: Int, shape: Shape): Shape = Fix(Location(x, y, shape))

    def group(shapes: Shape*): Shape = Fix(Group(shapes*))
  end Shape

  given Eq[Shape] = Eq.fromUniversalEquals

  given Show[Shape] = Show.fromToString

end structures
