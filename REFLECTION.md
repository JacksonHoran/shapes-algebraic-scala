# Reflection

## Comparison with project 1a

- **Modifiability:** A new behavior is one small algebra; recursion lives only in `cata`. A new kind of shape still means updating `ShapeF`, its Functor, and every algebra, as in 1a.
- **Integrability:** Behaviors are plain values (`Algebra[ShapeF, A]`) that work with any Droste scheme and Cats abstraction.
- **Portability:** Same as 1a (JVM Scala), plus dependencies on Cats and Droste.
- **Performance:** Slightly slower due to `Fix` wrapping and generic `map`; `cata` is not stack-safe for very deep trees.
- **Reliability:** Algebras are total and nonrecursive, so there is no hand-written recursion to get wrong, and law tests verify the Functor.
- **Ease of creation:** Harder up front because functors, fixpoints, and algebras are abstract, but each behavior is then only a few lines.
- **Reusability:** One `cata` and one Functor serve every behavior, and algebras work with other recursion schemes too.
- **Testability:** An algebra can be tested on a single node, without building a whole tree.

## foldRight vs. cata

`foldRight` flattens the tree into a sequence of leaves and discards the structure; `cata` keeps it, combining each node's children's results.

- **size:** Works, since it only counts leaves.
- **height:** Does not work, because height depends on nesting, which flattening discards.
- **boundingBox:** Does not work with a plain flattening, because each leaf's box depends on the `Location` offsets above it. It works only if the traversal carries each leaf's absolute position, so the traversal is doing the structural work.

## Other notes

Separating *what* a behavior computes at one node from *how* the tree is traversed made each behavior much shorter than in 1a. The `@unchecked` pattern in `boundingBox` showed the cost of an informal contract, which a precise result type removes.
