package trace4cats.context.mtl

import cats.Applicative
import trace4cats.context.{Ask, Local}

/** Derives cats-mtl `Ask` and `Local` instances from the trace4cats ones in scope.
  *
  * {{{
  * import trace4cats.context.mtl.toMtl._
  * }}}
  *
  * Do not import [[fromMtl]] in the same scope: each direction would then look for the other.
  */
object toMtl extends ToMtlLowPriority {

  implicit def trace4catsLocalToMtl[F[_], R](implicit instance: Local[F, R]): cats.mtl.Local[F, R] =
    new cats.mtl.Local[F, R] {
      override def applicative: Applicative[F] = instance.F

      override def ask[R1 >: R]: F[R1] = instance.ask[R1]

      override def local[A](fa: F[A])(f: R => R): F[A] = instance.local(fa)(f)
    }

}

private[mtl] trait ToMtlLowPriority {

  implicit def trace4catsAskToMtl[F[_], R](implicit instance: Ask[F, R]): cats.mtl.Ask[F, R] =
    new cats.mtl.Ask[F, R] {
      override def applicative: Applicative[F] = instance.F

      override def ask[R1 >: R]: F[R1] = instance.ask[R1]
    }

}
