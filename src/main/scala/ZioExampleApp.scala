import zio._
import zio.console._
import zio.random._

import java.time.Instant
import zio.duration._

import java.io.IOException

object ZioExampleApp extends App {
  private val MAX_ATTEMPTS         = 10
  private val MAX_COMPUTE_ATTEMPTS = 4

  override def run(args: List[String]): URIO[ZEnv, ExitCode] = {
    var tick    = Instant.now()
    // Simple workflow showing a for-comprehension over ZIO effects
    val program = for {
      _        <- putStrLn("Starting ZIO example...")
      number   <- nextIntBetween(1, 100)
      doubled  <- ZIO.succeed(number * 2)
      _        <- putStrLn(s"Generated number: $number")
      _        <- putStrLn(s"Doubled value: $doubled")
      _        <- ZIO.effect(println(s"BEFORE: ${Instant.now()}"))
      computed <-
        computeWithRetries(number)
          .catchAll(err =>
            ZIO.effectTotal(
              println(s"Se alcanzaron $MAX_COMPUTE_ATTEMPTS intentos para computeSomething. Error: ${err.getMessage}")
            ) *> ZIO.succeed(-1)
          )
      _        <- putStrLn(s"Resultado final del compute: $computed")
      _        <- ZIO.effect(println(s"AFTER:${Instant.now()}"))
      _        <- putStrLn("ZIO example completed.")
    } yield ExitCode.success

    program
      .retry(
        (Schedule.fibonacci(1.second) && Schedule.recurs(MAX_ATTEMPTS)).tapInput { e: Throwable =>
          ZIO.succeed({
            println(s"awaited ${Instant.now().toEpochMilli - tick.toEpochMilli} ms, exception: ${e.getMessage}")
            tick = Instant.now()
          })
        }.tapOutput { case (backoff, attempt) =>
          ZIO.succeed(
            println(
              s"backoff=${backoff.getSeconds}s, attempt=${attempt}, remaining_retries=${MAX_ATTEMPTS - attempt}, "
            )
          )
        }
      )
      .catchAll { e =>
        putStrLn(s"Se alcanzó el máximo de reintentos. Error: ${e.getMessage}").as(ExitCode.success).orDie
      }
  }

  private def computeWithRetries(input: Int, attempt: Int = 1): ZIO[Any, Throwable, Int] =
    UtilsExample.computeSomething(input).catchAll { err =>
      val remaining = Math.max(0, MAX_COMPUTE_ATTEMPTS - attempt)
      ZIO.effectTotal(println(s"Reintento actual: $attempt, reintentos restantes: $remaining")) *>
        (if (remaining <= 0) ZIO.fail(err) else computeWithRetries(input, attempt + 1))
    }
}

object UtilsExample {
  // Example utility function to simulate some computation
  def computeSomething(input: Int) =
    if (input % 2 == 0)
      ZIO.succeed({
        println(s"Computing something with input: $input")
        input + 10
      })
    else
      ZIO.fail({
        println(s"Failed computation for input: $input")
        new RuntimeException("Odd input not allowed")
      })

}
