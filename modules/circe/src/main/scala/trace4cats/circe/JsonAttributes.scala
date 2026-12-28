package trace4cats.circe

import cats.syntax.all._
import io.circe.Json
import trace4cats.model.AttributeValue
import trace4cats.model.AttributeValue._

object JsonAttributes {

  /** Flattens a JSON value into key/attribute-value pairs that can be added to a span with `Trace.putAll`, or with
    * `putJson` from [[syntax]].
    *
    * Object fields and array elements are appended to `key`, separated by dots (`key.field`, `key.0`). An array whose
    * elements all have the same primitive type becomes a single list attribute; any other array is flattened element by
    * element. `null` values are dropped and an empty array becomes an empty string.
    *
    * For example, flattening
    * {{{
    * { "name": "a", "tags": ["x", "y"], "items": [{ "id": 1 }, { "id": 2 }], "missing": null }
    * }}}
    * under the key `request` gives
    * {{{
    * request.name       -> "a"
    * request.tags       -> ["x", "y"]
    * request.items.0.id -> 1
    * request.items.1.id -> 2
    * }}}
    */
  def flatten(key: String, json: Json): List[(String, AttributeValue)] =
    json.fold(
      List.empty,
      bool => List(key -> BooleanValue(bool)),
      num => List(key -> num.toLong.fold[AttributeValue](DoubleValue(num.toDouble))(LongValue(_))),
      str => List(key -> StringValue(str)),
      vec =>
        vec.toList.toNel.fold(List[(String, AttributeValue)](key -> StringValue(""))) { nel =>
          lazy val asLong = nel.traverse(_.as[Long]).map[AttributeValue](LongList(_))
          lazy val asDouble = nel.traverse(_.as[Double]).map[AttributeValue](DoubleList(_))
          lazy val asBoolean = nel.traverse(_.as[Boolean]).map[AttributeValue](BooleanList(_))
          lazy val asString = nel.traverse(_.as[String]).map[AttributeValue](StringList(_))

          asLong
            .orElse(asDouble)
            .orElse(asBoolean)
            .orElse(asString)
            .map(value => List(key -> value))
            .getOrElse(nel.toList.zipWithIndex.flatMap { case (json, i) => flatten(s"$key.$i", json) })
        },
      _.toList.flatMap { case (k, v) => flatten(s"$key.$k", v) }
    )

}
