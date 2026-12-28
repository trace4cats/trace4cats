package trace4cats.circe

import cats.data.{Kleisli, NonEmptyList}
import cats.effect.IO
import cats.effect.unsafe.implicits.global
import io.circe.Json
import io.circe.syntax._
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import trace4cats.circe.syntax._
import trace4cats.kernel.{Span, SpanSampler}
import trace4cats.model.AttributeValue._
import trace4cats.model.SpanKind
import trace4cats.{RefSpanCompleter, Trace}

class SyntaxSpec extends AnyFlatSpec with Matchers {

  type F[A] = Kleisli[IO, Span[IO], A]

  behavior.of("Trace.putJson")

  it should "add the flattened JSON to the current span" in {
    val json = Json.obj("name" := "a", "tags" := List("x", "y"), "items" := List(Json.obj("id" := 1)))

    val attributes = (for {
      completer <- RefSpanCompleter[IO]("test")
      _ <- Span.root[IO]("root", SpanKind.Internal, SpanSampler.always, completer).use {
        Trace[F].putJson("request", json).run
      }
      spans <- completer.get
    } yield spans.head.attributes.map { case (k, v) => k -> v.value.value }).unsafeRunSync()

    attributes.shouldBe(
      Map(
        "request.name" -> StringValue("a"),
        "request.tags" -> StringList(NonEmptyList.of("x", "y")),
        "request.items.0.id" -> LongValue(1L)
      ).map { case (k, v) => k -> v.value.value }
    )
  }

}
