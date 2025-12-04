package model.db

import java.time.Instant

case class User(
  id: String,
  nombre: String,
  email: String,
  lastUpdatedDttm: Instant
)
