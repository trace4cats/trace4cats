package trace4cats.dynamic.config

import cats.effect.kernel.{Resource, Temporal}
import cats.kernel.Eq
import cats.syntax.applicative._
import trace4cats.RateSpanSampler
import trace4cats.kernel.SpanSampler
import trace4cats.rate.{DynamicTokenBucket, TokenBucket, TokenInterval}

sealed trait SamplerConfig {

  /** Builds the sampler this configuration describes.
    *
    * When `onServiceBoundaries` is set, `SpanKind.Server` and `SpanKind.Consumer` spans get their own sample decision,
    * whatever the parent's decision was. Every other span follows `rootSpansOnly`. See `SpanSampler.serviceBoundary`.
    */
  def toSpanSampler[F[_]: Temporal]: Resource[F, SpanSampler[F]] = {
    type R[A] = Resource[F, A]
    this match {
      case SamplerConfig.Always => SpanSampler.always[F].pure[R]
      case SamplerConfig.Never => SpanSampler.never[F].pure[R]
      case SamplerConfig.Probabilistic(probability, rootSpansOnly, onServiceBoundaries) =>
        SpanSampler
          .serviceBoundary(
            SpanSampler.probabilistic[F](probability, rootSpansOnly = rootSpansOnly && !onServiceBoundaries),
            SpanSampler.probabilistic[F](probability, rootSpansOnly = rootSpansOnly)
          )
          .pure[R]
      case SamplerConfig.Rate(bucketSize, tokenRate, rootSpansOnly, onServiceBoundaries) =>
        TokenInterval(tokenRate).fold(SpanSampler.always[F].pure[R]) { interval =>
          DynamicTokenBucket.create[F](bucketSize, interval).map { implicit tb: TokenBucket[F] =>
            SpanSampler.serviceBoundary(
              RateSpanSampler[F](rootSpansOnly = rootSpansOnly && !onServiceBoundaries),
              RateSpanSampler[F](rootSpansOnly = rootSpansOnly)
            )
          }
        }
    }
  }

}

object SamplerConfig {
  case object Always extends SamplerConfig
  case object Never extends SamplerConfig
  case class Probabilistic(probability: Double, rootSpansOnly: Boolean = true, onServiceBoundaries: Boolean = false)
      extends SamplerConfig
  case class Rate(
    bucketSize: Int,
    tokenRate: Double,
    rootSpansOnly: Boolean = true,
    onServiceBoundaries: Boolean = false
  ) extends SamplerConfig

  implicit val eq: Eq[SamplerConfig] = Eq.instance {
    case (Always, Always) => true
    case (Never, Never) => true
    case (
          Probabilistic(probability1, rootSpansOnly1, boundaries1),
          Probabilistic(probability2, rootSpansOnly2, boundaries2)
        ) =>
      Eq[Double].eqv(probability1, probability2) && rootSpansOnly1 == rootSpansOnly2 && boundaries1 == boundaries2
    case (
          Rate(bucketSize1, tokenRate1, rootSpansOnly1, boundaries1),
          Rate(bucketSize2, tokenRate2, rootSpansOnly2, boundaries2)
        ) =>
      Eq[Int].eqv(bucketSize1, bucketSize2) && Eq[Double].eqv(tokenRate1, tokenRate2) &&
      rootSpansOnly1 == rootSpansOnly2 && boundaries1 == boundaries2
    case (_, _) => false
  }
}
