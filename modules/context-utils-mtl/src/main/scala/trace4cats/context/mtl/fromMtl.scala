package trace4cats.context.mtl

import cats.Monad
import trace4cats.context.{Ask, Local}

/** Derives trace4cats `Ask` and `Local` instances from the cats-mtl ones in scope.
  *
  * {{{
  * import trace4cats.context.mtl.fromMtl._
  * }}}
  *
  * trace4cats needs a `Monad` where cats-mtl only needs an `Applicative`, so `F` must have one.
  *
  * Do not import [[toMtl]] in the same scope: each direction would then look for the other.
  */
object fromMtl extends FromMtlLowPriority {

  implicit def mtlLocalToTrace4cats[F[_]: Monad, R](implicit instance: cats.mtl.Local[F, R]): Local[F, R] =
    new Local[F, R] {
      override def F: Monad[F] = Monad[F]

      override def ask[R1 >: R]: F[R1] = instance.ask[R1]

      override def local[A](fa: F[A])(f: R => R): F[A] = instance.local(fa)(f)
    }

}

private[mtl] trait FromMtlLowPriority {

  implicit def mtlAskToTrace4cats[F[_]: Monad, R](implicit instance: cats.mtl.Ask[F, R]): Ask[F, R] =
    Ask.make(instance.ask[R])

}
