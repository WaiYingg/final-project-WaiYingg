package waiying.model

import scalikejdbc.*

case class User(
                 id: Long,
                 fullName: String,
                 phoneNumber: Option[String],
                 email: String,
                 password: String
               )

object User extends SQLSyntaxSupport[User]:
  override val tableName = "USERS"

  def apply(rs: WrappedResultSet): User = new User(
    id = rs.long("id"),
    fullName = rs.string("full_name"),
    phoneNumber = rs.stringOpt("phone_number"),
    email = rs.string("email"),
    password = rs.string("password")
  )

  def initializeTable()(using session: DBSession): Unit =
    sql"""
      CREATE TABLE USERS (
        id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
        full_name VARCHAR(100) NOT NULL,
        phone_number VARCHAR(20),
        email VARCHAR(100) UNIQUE NOT NULL,
        password VARCHAR(100) NOT NULL
      )
    """.execute.apply()

  def create(fullName: String, phoneNumber: Option[String], email: String, password: String)(using session: DBSession): Boolean =
    val phone = phoneNumber.getOrElse(null)
    sql"""
      INSERT INTO USERS (full_name, phone_number, email, password)
      VALUES ($fullName, $phone, $email, $password)
    """.update.apply() > 0

  def findByEmail(email: String)(using session: DBSession): Option[User] =
    sql"SELECT * FROM USERS WHERE email = $email"
      .map(rs => apply(rs))
      .single
      .apply()

  def findByEmailAndPassword(email: String, password: String)(using session: DBSession): Option[User] =
    sql"SELECT * FROM USERS WHERE email = $email AND password = $password"
      .map(rs => apply(rs))
      .single
      .apply()
