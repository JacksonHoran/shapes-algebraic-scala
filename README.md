A shapes domain model in Scala based on F-algebras: shapes are the least fixpoint of the non-recursive functor `ShapeF`, and behaviors such as bounding box, size, depth, and scale are defined as `ShapeF`-algebras applied with `cata` from the [Droste](https://github.com/higherkindness/droste) recursion schemes library.

To compile:

      sbt compile

To run the tests:

      sbt test
