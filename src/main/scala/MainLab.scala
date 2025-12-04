import com.typesafe.config.ConfigFactory
import repository.{TareaRepository, UserRepository}
import slick.jdbc.PostgresProfile.api._

import java.time.Instant
import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global
import scala.io.Source
import scala.util.Random
import io.circe.generic.auto._
import io.circe.syntax._

object MainLab extends App {
  // Cargamos configuración
  val config = ConfigFactory.load()
  val db     = Database.forConfig("db.default", config)

  val repoUser               = new UserRepository(db)
  val repoTarea              = new TareaRepository(db)
  val names                  = Source.fromFile("names.txt").getLines().toList
  val surnames: List[String] = Source.fromFile("surnames.txt").getLines().toList

  def aFunction = {
    val EVENT_TYPES = "AUDIT|OFFICIAL".split("\\|").toList
    println(s"result=${EVENT_TYPES.map(item => s"tipe_one=${item.take(5)} -> type_two=${item.takeRight(8)}").asJson}")
    println(s"EVENT_TYPES=${EVENT_TYPES.asJson.noSpaces}")
  }

  def randomUsers(count: Int) = {
    val chars            = "abcdefghijklmnñopqrstuvwxyz"
    // Leer todo el contenido como String
    val at: List[String] = Source.fromFile("verbos.txt").getLines().toList

    // Leer línea por línea

    val max = math.max(names.length, surnames.length)

    // Leer y procesar línea por línea (eficiente para archivos grandes)
    (0 to count).map { _ =>
      val rand     = new Random()
      val name     = names(rand.nextInt(names.length))
      val surname  = surnames(rand.nextInt(surnames.length))
      val userName = name + " " + surname
      val email    = name.toLowerCase + "_" + surname.toLowerCase + "@" + at(rand.nextInt(at.length)) + "." + chars(
        rand.nextInt(chars.length)
      ) + chars(rand.nextInt(chars.length)) + chars(rand.nextInt(chars.length))
      val user     = model.db.User(UUID.randomUUID().toString, userName, email, Instant.now())
      println(s"lab_user=${user.asJson.noSpaces}")
      user

    }
  }

  // Ejemplo: crear la tabla, insertar un usuario y listar
  val setup = DBIO
    .seq(
      repoUser.table.schema.dropIfExists,
      repoUser.table.schema.create,
      repoUser.bulkInsert(randomUsers(100))
    )
    .andThen(repoUser.findIn(List("Juanx Pérez", "Manolo Lopez")).map(_.foreach(println)))
    .andThen(repoUser.findLike("jes").map(_.foreach(println)))

  // Ejecutamos
  //Await.result(db.run(setup), 30.seconds)
  aFunction
  db.close()
}
