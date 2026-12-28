package trace4cats.circe

import cats.data.NonEmptyList
import io.circe.Json
import io.circe.syntax._
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import trace4cats.model.AttributeValue
import trace4cats.model.AttributeValue._

class JsonAttributesSpec extends AnyFlatSpec with Matchers {

  behavior.of("JsonAttributes.flatten")

  it should "flatten a JSON value into key/attribute-value pairs" in {
    val json = Json.obj(
      "a_string" := "some value",
      "a_long" := 42L,
      "a_double" := 25.01,
      "a_boolean" := true,
      "null_value" := Json.Null,
      "an_empty_array" := Json.arr(),
      "an_array" := Json.arr(Json.obj("a" := 1, "b" := "2"), Json.obj("a" := 2, "b" := "1")),
      "an_object" := Json.obj(
        "nested_1" := Json.obj("nested_2" := "some_value", "nested_2_array" := List(1, 2, 3, 4, 5))
      )
    )

    val expected = List[(String, AttributeValue)](
      "initial.a_string" -> StringValue("some value"),
      "initial.a_long" -> LongValue(42L),
      "initial.a_double" -> DoubleValue(25.01),
      "initial.a_boolean" -> BooleanValue(true),
      "initial.an_empty_array" -> StringValue(""),
      "initial.an_array.0.a" -> LongValue(1L),
      "initial.an_array.0.b" -> StringValue("2"),
      "initial.an_array.1.a" -> LongValue(2L),
      "initial.an_array.1.b" -> StringValue("1"),
      "initial.an_object.nested_1.nested_2" -> StringValue("some_value"),
      "initial.an_object.nested_1.nested_2_array" -> LongList(NonEmptyList.of(1L, 2L, 3L, 4L, 5L))
    )

    def unwrap(attributes: List[(String, AttributeValue)]) = attributes.map { case (k, v) => k -> v.value.value }

    unwrap(JsonAttributes.flatten("initial", json)).shouldBe(unwrap(expected))
  }

}
