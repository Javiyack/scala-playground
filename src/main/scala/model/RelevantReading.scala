package model

import io.circe.{Decoder, Encoder}
import org.scanamo.DynamoFormat

import java.time.Instant
import java.time.temporal.ChronoUnit

object RelevantReading {

  sealed trait BaselineType {
    val value: String
  }

  case object Adjustable extends BaselineType {
    override val value: String = "ADJUSTABLE"
  }

  case object NonAdjustable extends BaselineType {
    override val value: String = "NON_ADJUSTABLE"
  }

  object BaselineType {
    def apply(s: String): Option[BaselineType] =
      s match {
        case "ADJUSTABLE"     => Some(Adjustable)
        case "NON_ADJUSTABLE" => Some(NonAdjustable)
        case _                => None
      }

    def unapply(bt: BaselineType): String = bt.value
  }

  object BaselineRequestType {
    val ADHOC = "adhoc"
    val FETCH = "fetch"
  }

  trait EntityType {
    val code: String
  }

  case object Registration extends EntityType {
    override val code: String = "REGISTRATION"
  }

  case object Portfolio extends EntityType {
    override val code: String = "PORTFOLIO"
  }

  object EntityType {
    def apply(str: String): Either[String, EntityType] = str match {
      case "REGISTRATION" => Right(Registration)
      case "PORTFOLIO"    => Right(Portfolio)
      case other          => Left(s"Invalid EntityType: ${other}")
    }

    def unapply(arg: EntityType): String = arg.code

    implicit val entityTypeEncoder: Encoder[EntityType] = Encoder[String].contramap(unapply)
    implicit val entityTypeDecoder: Decoder[EntityType] = Decoder[String].emap(apply)

    implicit val entityTypeFormat: DynamoFormat[EntityType] =
      DynamoFormat.coercedXmap[EntityType, String, IllegalArgumentException](
        str => EntityType.apply(str).getOrElse(Registration),
        EntityType.unapply
      )
  }

  case class BaselineDrEntity(
    dr_entity_id: String,
    event_node_id: Option[String] = None,
    dr_entity_type: Option[EntityType] = None,
    adjustment_start_time: Option[Instant],
    adjustment_end_time: Option[Instant]
  )

  case class BaselineRequestBody(
    product_id: String,
    start_time: Instant,
    end_time: Instant,
    event_start_time: Option[Instant],
    event_end_time: Option[Instant],
    notification_time: Option[Instant],
    baseline_display_buffer: Long,
    dr_entities: List[BaselineDrEntity],
    requested_granularity_ms: Long,
    portfolio_id: Option[String] = None,
    max_interval_lookback: Option[Int] = None,
    request_type: Option[String] = Some(BaselineRequestType.FETCH),
    key_id: Option[String] = None,
    baseline_def_id: Option[Int] = None,
    dr_entity_type: Option[EntityType] = Some(Registration),
    event_type: Option[String] = None
  )

  case class RelevantReadingRow(
    baseline_req_id: String,
    latest_time_relevant: Long,                                          // seconds
    baseline_type: BaselineType,
    baseline_request: Option[BaselineRequestBody],
    registration_type_multiplier: Int,
    event_start_ms: Option[Long],
    // FIXME These fields are optional for now to support existing records
    // because every row is always created for a combination of event_node_id and event_id
    event_node_id: Option[String],
    event_id: Option[String],
    adjustment_window_start: Option[Long],                               // seconds
    adjustment_window_end: Option[Long],                                 // seconds
    last_updated_ms: Long,                                               // milliseconds
    ttl: Long = Instant.now().plus(365, ChronoUnit.DAYS).getEpochSecond, // seconds
    refreshed_dttm: Option[Instant] = None,
    need_additional_adhoc_request: Option[Boolean] = None
  )

}
