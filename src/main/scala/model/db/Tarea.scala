package model.db

import java.time.Instant

case class Tarea(
  id: String,
  usuarioId: String,
  descripcion: String,
  completed: Boolean,
  lastUpdatedDttm: Instant
)
