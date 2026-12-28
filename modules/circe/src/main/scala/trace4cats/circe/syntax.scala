package trace4cats.circe

import io.circe.Json
import trace4cats.Trace

object syntax {

  final implicit class TraceJsonOps[F[_]](private val trace: Trace[F]) extends AnyVal {

    /** Adds `json` to the current span, flattened under `key` with [[JsonAttributes.flatten]]. */
    def putJson(key: String, json: Json): F[Unit] = trace.putAll(JsonAttributes.flatten(key, json): _*)

  }

}
