import model.ParsedJsonJson.ParsedJson
import io.circe.generic.auto._
import io.circe.syntax._
import io.circe.parser._
import model.ParsedJsonJson
import model.RelevantReading.RelevantReadingRow
import zio.ZIO
import zio.Chunk
import zio.duration.durationInt

import java.time.Instant
import java.time.temporal.ChronoUnit

object AnApp extends App {
  // Cargamos configuración
  val json1 =
    """{
      |    "baseline_req_id": "000000000-14bd-443b-8d98-06b466f83545",
      |    "latest_time_relevant": 1749756000,
      |    "baseline_type": {
      |        "NonAdjustable": {}
      |    },
      |    "baseline_request": {
      |        "product_id": "22afcbb0-2db2-462f-8051-bf068245112c",
      |        "start_time": "2025-06-12T18:00:00Z",
      |        "end_time": "2025-06-12T18:20:00Z",
      |        "event_start_time": null,
      |        "event_end_time": null,
      |        "notification_time": null,
      |        "baseline_display_buffer": 60,
      |        "dr_entities": [
      |            {
      |                "dr_entity_id": "dcb3fd30-623e-4a38-ad93-229cfcba52a7",
      |                "event_node_id": "928c8e70-466d-11f0-ad9f-4bb7f1c264bf",
      |                "dr_entity_type": "REGISTRATION",
      |                "adjustment_start_time": "2025-06-12T18:00:00Z",
      |                "adjustment_end_time": "2025-06-12T18:00:00Z"
      |            }
      |        ],
      |        "requested_granularity_ms": 60000,
      |        "portfolio_id": "df011abc-20ca-40bf-984c-3c5c78250e58",
      |        "max_interval_lookback": null,
      |        "request_type": "fetch",
      |        "key_id": null,
      |        "baseline_def_id": null,
      |        "dr_entity_type": "REGISTRATION",
      |        "event_type": "READINESS_TEST"
      |    },
      |    "registration_type_multiplier": 1,
      |    "event_start_ms": 1749751200000,
      |    "event_node_id": "928c8e70-466d-11f0-ad9f-4bb7f1c264bf",
      |    "event_id": "92552ac0-466d-11f0-a9fc-812ba8548447",
      |    "adjustment_window_start": 1749751200,
      |    "adjustment_window_end": 1749751200,
      |    "last_updated_ms": 1749751331311,
      |    "ttl": 1749756900,
      |    "need_additional_adhoc_request": false
      |}""".stripMargin

  val json2     =
    """{
      |    "baseline_req_id": "636cbdc4-14bd-443b-8d98-06b466f83545",
      |    "latest_time_relevant": 1749756000,
      |    "baseline_type": {
      |        "NonAdjustable": {}
      |    },
      |    "baseline_request": {
      |        "product_id": "22afcbb0-2db2-462f-8051-bf068245112c",
      |        "start_time": "2025-06-12T18:00:00Z",
      |        "end_time": "2025-06-12T18:20:00Z",
      |        "event_start_time": null,
      |        "event_end_time": null,
      |        "notification_time": null,
      |        "baseline_display_buffer": 60,
      |        "dr_entities": [
      |            {
      |                "dr_entity_id": "dcb3fd30-623e-4a38-ad93-229cfcba52a7",
      |                "event_node_id": "928c8e70-466d-11f0-ad9f-4bb7f1c264bf",
      |                "dr_entity_type": "REGISTRATION",
      |                "adjustment_start_time": "2025-06-12T18:00:00Z",
      |                "adjustment_end_time": "2025-06-12T18:00:00Z"
      |            }
      |        ],
      |        "requested_granularity_ms": 60000,
      |        "portfolio_id": "df011abc-20ca-40bf-984c-3c5c78250e58",
      |        "max_interval_lookback": null,
      |        "request_type": "fetch",
      |        "key_id": null,
      |        "baseline_def_id": null,
      |        "dr_entity_type": "REGISTRATION",
      |        "event_type": "READINESS_TEST"
      |    },
      |    "registration_type_multiplier": 1,
      |    "event_start_ms": 1749751200000,
      |    "event_node_id": "928c8e70-466d-11f0-ad9f-4bb7f1c264bf",
      |    "event_id": "92552ac0-466d-11f0-a9fc-812ba8548447",
      |    "adjustment_window_start": 1749751200,
      |    "adjustment_window_end": 1749751200,
      |    "last_updated_ms": 1749751331311,
      |    "ttl": 1749756900,
      |    "refreshed_dttm": "2025-06-12T18:02:09.492Z",
      |    "need_additional_adhoc_request": false
      |}""".stripMargin
  val json3     =
    """{
      |    "baseline_req_id": "636cbdc4-14bd-443b-8d98-06b466f83545",
      |    "latest_time_relevant": 1749756000,
      |    "baseline_type": {
      |        "NonAdjustable": {}
      |    },
      |    "baseline_request": {
      |        "product_id": "22afcbb0-2db2-462f-8051-bf068245112c",
      |        "start_time": "2025-06-12T18:00:00Z",
      |        "end_time": "2025-06-12T18:20:00Z",
      |        "event_start_time": null,
      |        "event_end_time": null,
      |        "notification_time": null,
      |        "baseline_display_buffer": 60,
      |        "dr_entities": [
      |            {
      |                "dr_entity_id": "dcb3fd30-623e-4a38-ad93-229cfcba52a7",
      |                "event_node_id": "928c8e70-466d-11f0-ad9f-4bb7f1c264bf",
      |                "dr_entity_type": "REGISTRATION",
      |                "adjustment_start_time": "2025-06-12T18:00:00Z",
      |                "adjustment_end_time": "2025-06-12T18:00:00Z"
      |            }
      |        ],
      |        "requested_granularity_ms": 60000,
      |        "portfolio_id": "df011abc-20ca-40bf-984c-3c5c78250e58",
      |        "max_interval_lookback": null,
      |        "request_type": "fetch",
      |        "key_id": null,
      |        "baseline_def_id": null,
      |        "dr_entity_type": "REGISTRATION",
      |        "event_type": "READINESS_TEST"
      |    },
      |    "registration_type_multiplier": 1,
      |    "event_start_ms": 1749751200000,
      |    "event_node_id": "928c8e70-466d-11f0-ad9f-4bb7f1c264bf",
      |    "event_id": "92552ac0-466d-11f0-a9fc-812ba8548447",
      |    "adjustment_window_start": 1749751200,
      |    "adjustment_window_end": 1749751200,
      |    "last_updated_ms": 1749751331311,
      |    "ttl": 1749756907,
      |    "refreshed_dttm": "2025-06-12T18:02:09.492Z",
      |    "need_additional_adhoc_request": false
      |}""".stripMargin
  val rrr1      = decode[RelevantReadingRow](json1).toOption.toList
  val rrr2      = decode[RelevantReadingRow](json2).toOption.toList
  val rrr3      = decode[RelevantReadingRow](json3).toOption.toList
  val all       = rrr1.concat(rrr2)
  val refreshed = Chunk.fromIterable(rrr3)

  val previousRelevantReadings = all.filterNot { existing =>
    println(s"refresh_baselines_request_id  = ${refreshed.map(_.baseline_req_id).mkString}")
    println(s"existing_baselines_request_id = ${existing.baseline_req_id}")
    println(
      s"refresh_baselines - contains existing=${refreshed.map(_.baseline_req_id).contains(existing.baseline_req_id)}"
    )
    refreshed.map(_.baseline_req_id).contains(existing.baseline_req_id)
  }
  if (previousRelevantReadings.nonEmpty)
    println(
      s"refresh_baselines - Expiring previous RelevantReading baseline_req_id=${previousRelevantReadings.map(_.baseline_req_id).asJson.noSpaces}"
    )

  println(previousRelevantReadings.asJson.noSpaces)

  val input =
    """{
      |  "compilerOptions": {
      |    "target": "ES2020",
      |    "useDefineForClassFields": true,
      |    "module": "NodeNext",
      |    "moduleResolution": "NodeNext",
      |    "strict": true,
      |    "jsx": 12.67,
      |    "esModuleInterop": true,
      |    "forceConsistentCasingInFileNames": true,
      |    "skipLibCheck": true,
      |    "types": [
      |      "node"
      |    ]
      |  },
      |  "include": [
      |    "src",
      |    "vite.config.ts",
      |    "tests"
      |  ],
      |  "exclude": [
      |    "dist",
      |    "node_modules"
      |  ]
      |}""".stripMargin

//  case class CompilerOption(esModuleInterop: Boolean, forceConsistentCasingInFileNames: Boolean, jsx: Double, module: String, moduleResolution: String, skipLibCheck: Boolean, strict: Boolean, target: String, types: List[String], useDefineForClassFields: Boolean)
//
//  case class ParsedJson(compilerOptions: CompilerOption, exclude: List[String], include: List[String])

  val parsedJson = ParsedJsonJson
    .parse(input)
    .fold(
      err => {
        println(s"error: $err")
        None
      },
      value => Some(value)
    )
  println(s"parsedJson = ${parsedJson.asJson.spaces2}")

  case class Performance(intervalDttmUtc: Option[Instant],
                         baselineValue: Option[Double],
                         targetValue: Option[Double],
                         targetUom: Option[String],
                         expectedCapacityValue: Option[Double],
                         targetValueDa: Option[Double]
  )
  case class Instruction(startDttm: Instant, targetValue: Double, capacityValue: Double)
  case class EventNodeFieldsForCalculation(
    declaredAvailabilityValue: Option[Double],
    targetInstruction: Option[List[Instruction]],
    capacityInstruction: Option[List[Instruction]],
    expectedCapacity: Option[Double],
    registrationType: Option[String],
    eventActionType: Option[String],
    computedExpectedCapacity: Option[Double]
  )

  val instruction =
    Instruction(startDttm = Instant.now().truncatedTo(ChronoUnit.MINUTES), targetValue = 80, capacityValue = 430)

  val performance = Performance(
    intervalDttmUtc = Some(Instant.now().truncatedTo(ChronoUnit.SECONDS)),
    baselineValue = Some(500),
    targetValue = Some(180),
    targetValueDa = Some(120),
    targetUom = Some("KW"),
    expectedCapacityValue = Some(400)
  )

  def computeExpectedCapacity(baseline: Double, target: Double): Double =
    target - baseline
  val calculationFields                                                 = EventNodeFieldsForCalculation(
    declaredAvailabilityValue = Some(350),
    targetInstruction = Some(List(instruction)),
    capacityInstruction = Some(List(instruction)),
    expectedCapacity = Some(400),
    registrationType = Some("DROP_TO"),
    eventActionType = Some("OFFICIAL"),
    computedExpectedCapacity = None
  )
  val intervalRequestedCapacity                                         = calculationFields.capacityInstruction
    .flatMap(ci =>
      ci
        .find(r =>
          Some(performance).exists(interval =>
            interval.intervalDttmUtc.exists(intervalDttm => intervalDttm.isAfter(r.startDttm))
          )
        )
    )
    .map(_.capacityValue)

  val nodeExpectedCapacity       = calculationFields.expectedCapacity
  val computedExpectedCapacity   = calculationFields.computedExpectedCapacity.orElse(nodeExpectedCapacity)
  val applicableExpectedCapacity =
    intervalRequestedCapacity.orElse(computedExpectedCapacity).orElse(nodeExpectedCapacity)

  def updateTargetsAndCapacity(
    per: Performance,
    dBfields: Option[EventNodeFieldsForCalculation]
  ): Option[Performance] =
    for {
      baseline             <- per.baselineValue
      _                     = println(s"1. $baseline")
      declaredAvailability <- dBfields.map(_.declaredAvailabilityValue)
      _                     = println(s"2. $declaredAvailability")
      requestedTargets     <- dBfields.map(_.targetInstruction)
      _                     = println(s"3. $requestedTargets")
      requestedCapacities  <- dBfields.map(_.capacityInstruction)
      _                     = println(s"4. $requestedCapacities")
      requestedTarget       =
        requestedTargets.fold(None: Option[Double])(
          _.find(r => per.intervalDttmUtc.exists(intervalDttm => intervalDttm.isAfter(r.startDttm))).map(_.targetValue)
        )
      requestedCapacity     = requestedCapacities.fold(None: Option[Double])(
                                _.find(r => per.intervalDttmUtc.exists(intervalDttm => intervalDttm.isAfter(r.startDttm)))
                                  .map(_.capacityValue)
                              )
      expectedCapacity     <- dBfields.flatMap(_.expectedCapacity)
      _                     = println(s"5. $expectedCapacity")
      formulas             <- dBfields.map(_.registrationType)
      _                     = println(s"6. $formulas")
      eventActionType      <- dBfields.map(_.eventActionType)
      _                     = println(s"7. $eventActionType")
      resultingTarget       = requestedTarget
                                .orElse(requestedCapacity.map(reqCap => baseline - reqCap))
                                .orElse(Some(baseline - expectedCapacity))
      resultingCapacity     = requestedCapacity
                                .orElse(resultingTarget.map(baseline - _))
                                .orElse(Some(expectedCapacity))
      resultingTargetDA     = declaredAvailability.map(baseline - _)
    } yield {
      per.copy(
        targetValue = resultingTarget,
        targetUom = Some("KW"),
        expectedCapacityValue = resultingCapacity,
        targetValueDa = resultingTargetDA
      )
    }

  val updatedPerformance = updateTargetsAndCapacity(performance, Some(calculationFields))

  println(
    s"updated_performance=${updateTargetsAndCapacity(performance, Some(calculationFields)).map(_.asJson.noSpacesSortKeys).getOrElse("None")}"
  )

  case class Segment(startDttm: Instant, endDttm: Option[Instant])

  case class RequestedTarget(targetValue: Double)

  case class RequestedCapacity(expectedCapacityValue: Double, registered_capacity_value: Option[Double] = None)

  val isoDate = "2025-10-14T00:59:00.000Z"
  val duId    = "0bd9b660-a89b-11f0-aa16-05e7cefa55ce-2025-10-14T00:59:00.000Z"
  val id      = duId.substring(0, duId.length - isoDate.length - 1)
  val dttm    = duId.substring(duId.length - isoDate.length)

  println(s"< duId  = $duId >")
  println(s"< id    = $id >")
  println(s"< dttm  = $dttm >")

  for {
    _ <- ZIO.effect(println(s"BEFORE: ${Instant.now()}"))
    _ <- ZIO.sleep(10.second)
    _ <- ZIO.effect(println(s"AFTER:${Instant.now()}"))
  } yield ()

  println(s"- FIN -")
}
