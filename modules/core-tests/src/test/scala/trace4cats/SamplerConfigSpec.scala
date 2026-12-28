package trace4cats

import cats.effect.IO
import cats.effect.unsafe.implicits.global
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import org.scalatestplus.scalacheck.ScalaCheckDrivenPropertyChecks
import trace4cats.dynamic.config.SamplerConfig
import trace4cats.model.TraceFlags
import trace4cats.test.ArbitraryInstances

class SamplerConfigSpec extends AnyFlatSpec with Matchers with ScalaCheckDrivenPropertyChecks with ArbitraryInstances {

  behavior.of("SamplerConfig.toSpanSampler")

  it should "decide again on service boundaries and follow the parent elsewhere when onServiceBoundaries is set" in forAll {
    (parent: SpanContext, traceId: TraceId, name: String, kind: SpanKind) =>
      val sampledParent = parent.copy(traceFlags = TraceFlags(SampleDecision.Include))

      val expected = kind match {
        case SpanKind.Server | SpanKind.Consumer => SampleDecision.Drop
        case _ => SampleDecision.Include
      }

      SamplerConfig
        .Probabilistic(0.0, onServiceBoundaries = true)
        .toSpanSampler[IO]
        .use(_.shouldSample(Some(sampledParent), traceId, name, kind))
        .unsafeRunSync() should be(expected)
  }

  it should "follow the parent for every span kind when onServiceBoundaries is not set" in forAll {
    (parent: SpanContext, traceId: TraceId, name: String, kind: SpanKind) =>
      val sampledParent = parent.copy(traceFlags = TraceFlags(SampleDecision.Include))

      SamplerConfig
        .Probabilistic(0.0)
        .toSpanSampler[IO]
        .use(_.shouldSample(Some(sampledParent), traceId, name, kind))
        .unsafeRunSync() should be(SampleDecision.Include)
  }
}
