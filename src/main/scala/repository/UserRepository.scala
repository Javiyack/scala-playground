package repository

import model.db.User

import java.time.Instant
import slick.jdbc.PostgresProfile.api._
import slick.dbio.Effect
import slick.sql.FixedSqlStreamingAction

class Users(tag: Tag) extends Table[User](tag, "usuario") {
  def id              = column[String]("id", O.PrimaryKey)
  def nombre          = column[String]("nombre")
  def email           = column[String]("email")
  def lastUpdatedDttm = column[Instant]("last_updated_dttm")

  def * = (id, nombre, email, lastUpdatedDttm) <> (User.tupled, User.unapply)
}

class UserRepository(db: Database) {
  val table = TableQuery[Users]

  /** LISTAR TODOS (streaming) */
  def all(): FixedSqlStreamingAction[Seq[User], User, Effect.Read] =
    table.result

  /** OBTENER POR ID (streaming) */
  def findById(id: String): FixedSqlStreamingAction[Seq[User], User, Effect.Read] =
    table.filter(_.id === id).result

  /** OBTENER POR ID (streaming) */
  def findIn(types: List[String]): FixedSqlStreamingAction[Seq[User], User, Effect.Read] =
    table.filter(r => r.nombre.inSet(types)).result

  /** OBTENER POR ID (streaming) */
  def findLike(chars: String): FixedSqlStreamingAction[Seq[User], User, Effect.Read] =
    table.filter(r => r.email.like(s"%$chars%")).result

  /** CREAR */
  def create(u: User): DBIOAction[Int, NoStream, Effect.Write] =
    table += u

  /** BULK INSERT DE USUARIOS */
  def bulkInsert(users: Seq[User]): DBIOAction[Option[Int], NoStream, Effect.Write] =
    table ++= users

  /** ACTUALIZAR */
  def update(u: User): DBIOAction[Int, NoStream, Effect.Write] =
    table.filter(_.id === u.id).update(u)

  /** BORRAR */
  def delete(id: String): DBIOAction[Int, NoStream, Effect.Write] =
    table.filter(_.id === id).delete

  /** EJEMPLO DE MÉTODO STREAMING CON FILTRO POR FECHAS */
  def getUsersUpdatedBetween(
    dateFrom: Instant,
    dateTo: Instant
  ): FixedSqlStreamingAction[Seq[User], User, Effect.Read] =
    table
      .filter(r => r.lastUpdatedDttm > dateFrom && r.lastUpdatedDttm < dateTo)
      .result

  /** DROP TABLE USUARIO */
  def dropTable(): DBIOAction[Unit, NoStream, Effect.Schema] =
    table.schema.dropIfExists
}
