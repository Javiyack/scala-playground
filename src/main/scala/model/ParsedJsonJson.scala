package model

import io.circe._
import io.circe.parser._
import io.circe.JsonObject
import io.circe.Json
import io.circe.syntax._
import io.circe.generic.semiauto._
import io.circe.generic.auto._
import io.circe.syntax._
import io.circe.parser._

object ParsedJsonJson {
  implicit val compilerOptionDecoder: Decoder[CompilerOption]          = deriveDecoder[CompilerOption]
  implicit val compilerOptionEncoder: Encoder.AsObject[CompilerOption] = deriveEncoder[CompilerOption]

  implicit val parsedJsonDecoder: Decoder[ParsedJson]          = deriveDecoder[ParsedJson]
  implicit val parsedJsonEncoder: Encoder.AsObject[ParsedJson] = deriveEncoder[ParsedJson]

  case class CompilerOption(esModuleInterop: Boolean,
                            forceConsistentCasingInFileNames: Boolean,
                            jsx: Double,
                            module: String,
                            moduleResolution: String,
                            skipLibCheck: Boolean,
                            strict: Boolean,
                            target: String,
                            types: List[String],
                            useDefineForClassFields: Boolean
  )

  case class ParsedJson(compilerOptions: CompilerOption, exclude: List[String], include: List[String])

  def parse(json: String): Either[Error, ParsedJson] = decode[ParsedJson](json)

  implicit class ParsedJsonOps(val underlying: ParsedJson) extends AnyVal {
    def asJsonString(implicit e: Encoder[ParsedJson]): String = underlying.asJson.spaces2
  }
}
