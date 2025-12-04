package repository

import model.db.Tarea

import java.time.Instant
import slick.jdbc.PostgresProfile.api._
import slick.dbio.Effect
import slick.sql.FixedSqlStreamingAction

// Tabla y modelo de Tarea asociada a Usuario
class Tareas(tag: Tag) extends Table[Tarea](tag, "tarea") {
  def id              = column[String]("id", O.PrimaryKey)
  def usuarioId       = column[String]("usuario_id")
  def descripcion     = column[String]("descripcion")
  def completed       = column[Boolean]("completed")
  def lastUpdatedDttm = column[Instant]("last_updated_dttm")

  def * = (id, usuarioId, descripcion, completed, lastUpdatedDttm) <> (Tarea.tupled, Tarea.unapply)

  // Restricción de clave foránea con usuario
  def usuarioFk =
    foreignKey("fk_tarea_usuario", usuarioId, TableQuery[Users])(_.id, onDelete = ForeignKeyAction.Cascade)
}
class TareaRepository(db: Database) {
  private val table = TableQuery[Tareas]

  /** LISTAR TODAS LAS TAREAS (streaming) */
  def all(): FixedSqlStreamingAction[Seq[Tarea], Tarea, Effect.Read] =
    table.result

  /** LISTAR TAREAS POR USUARIO */
  def findByUsuario(usuarioId: String): FixedSqlStreamingAction[Seq[Tarea], Tarea, Effect.Read] =
    table.filter(_.usuarioId === usuarioId).result

  /** CREAR TAREA */
  def create(t: Tarea): DBIOAction[Int, NoStream, Effect.Write] =
    table += t

  /** ACTUALIZAR TAREA */
  def update(t: Tarea): DBIOAction[Int, NoStream, Effect.Write] =
    table.filter(_.id === t.id).update(t)

  /** BORRAR TAREA */
  def delete(id: String): DBIOAction[Int, NoStream, Effect.Write] =
    table.filter(_.id === id).delete

  /** BULK INSERT DE TAREAS */
  def bulkInsert(tasks: Seq[Tarea]): DBIOAction[Option[Int], NoStream, Effect.Write] =
    table ++= tasks

  /** DROP TABLE TAREA */
  def dropTable(): DBIOAction[Unit, NoStream, Effect.Schema] =
    table.schema.dropIfExists
}
