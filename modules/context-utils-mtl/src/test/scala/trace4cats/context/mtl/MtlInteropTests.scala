package trace4cats.context.mtl

import cats.data.Kleisli
import cats.laws.discipline.arbitrary._
import cats.laws.discipline.eq._
import cats.{Eq, Monad}
import org.scalacheck.Arbitrary
import trace4cats.context.laws.BaseSuite
import trace4cats.context.laws.discipline.{AskTests, LocalTests}
import trace4cats.context.{Ask, Local}

class MtlInteropTests extends BaseSuite {
  type F[A] = Kleisli[Option, String, A]

  implicit def eqKleisli[A, B](implicit arb: Arbitrary[A], ev: Eq[Option[B]]): Eq[Kleisli[Option, A, B]] =
    Eq.by((_: Kleisli[Option, A, B]).run)

  checkAll(
    "toMtl: Ask[Kleisli[Option, String, *], String]",
    cats.mtl.laws.discipline.AskTests[F, String](toMtl.trace4catsAskToMtl(Ask[F, String])).ask[Int]
  )

  checkAll(
    "toMtl: Local[Kleisli[Option, String, *], String]",
    cats.mtl.laws.discipline.LocalTests[F, String](toMtl.trace4catsLocalToMtl(Local[F, String])).local[String, Int]
  )

  checkAll(
    "fromMtl: Ask[Kleisli[Option, String, *], String]",
    AskTests[F, String](fromMtl.mtlAskToTrace4cats(Monad[F], cats.mtl.Ask[F, String])).ask[Int]
  )

  checkAll(
    "fromMtl: Local[Kleisli[Option, String, *], String]",
    LocalTests[F, String](fromMtl.mtlLocalToTrace4cats(Monad[F], cats.mtl.Local[F, String])).local[String, Int]
  )
}
