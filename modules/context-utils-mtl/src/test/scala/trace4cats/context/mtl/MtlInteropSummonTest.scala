package trace4cats.context.mtl

import cats.{Applicative, Monad}

object ToMtlSummonTest {
  import toMtl._

  implicit val trace4catsLocal: trace4cats.context.Local[Option, String] =
    new trace4cats.context.Local[Option, String] {
      override def F: Monad[Option] = Monad[Option]
      override def ask[R1 >: String]: Option[R1] = Some("context")
      override def local[A](fa: Option[A])(f: String => String): Option[A] = fa
    }

  val ask = implicitly[cats.mtl.Ask[Option, String]]
  val local = implicitly[cats.mtl.Local[Option, String]]
}

object FromMtlSummonTest {
  import fromMtl._

  implicit val mtlLocal: cats.mtl.Local[Option, String] = new cats.mtl.Local[Option, String] {
    override def applicative: Applicative[Option] = Applicative[Option]
    override def ask[R1 >: String]: Option[R1] = Some("context")
    override def local[A](fa: Option[A])(f: String => String): Option[A] = fa
  }

  val ask = implicitly[trace4cats.context.Ask[Option, String]]
  val local = implicitly[trace4cats.context.Local[Option, String]]
}
