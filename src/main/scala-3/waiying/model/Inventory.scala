package waiying.model

import scalikejdbc._
import java.time.LocalDateTime

/**
 * Represents a single inventory item.
 */
case class Inventory(
                      var id: Option[Long] = None, // ✅ Auto-generated
                      name: String,
                      category: String,
                      quantity: Int,
                      note: Option[String],
                      entryDateTime: LocalDateTime,
                      imagePath: Option[String]
                    ):
  def save(): Unit =
    id match {
      case Some(_) =>
        println(s"[UPDATE] Updating inventory with ID: ${id.get}")
        Inventory.update(this)
      case None =>
        println("[INSERT] Inserting new inventory")
        Inventory.insert(this)
    }

  def delete(): Unit =
    id.foreach { invId =>
      println(s"[DELETE] Deleting inventory with ID: $invId")
      Inventory.delete(invId)
    }

/**
 * Companion object for Inventory case class.
 */
object Inventory:
  given AutoSession.type = AutoSession

  def initializeTable(): Unit =
    if (!tableExists) {
      sql"""
        CREATE TABLE INVENTORY (
          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
          name VARCHAR(255) NOT NULL,
          category VARCHAR(100) NOT NULL,
          quantity INT NOT NULL,
          note VARCHAR(255),
          entry_datetime TIMESTAMP NOT NULL,
          image_path VARCHAR(255)
        )
      """.execute.apply()
      println("[INIT] Created INVENTORY table.")
    }

  def tableExists: Boolean =
    DB.getTable("INVENTORY").isDefined

  /** Inserts a new inventory item and updates its ID */
  def insert(item: Inventory): Unit =
    val generatedId = sql"""
      INSERT INTO INVENTORY (
        name, category, quantity, note, entry_datetime, image_path
      ) VALUES (
        ${item.name}, ${item.category}, ${item.quantity}, ${item.note},
        ${item.entryDateTime}, ${item.imagePath}
      )
    """.updateAndReturnGeneratedKey.apply()

    item.id = Some(generatedId)
    println(s"[INSERT] Inventory assigned ID: $generatedId")

  def update(item: Inventory): Unit =
    item.id.foreach { invId =>
      sql"""
        UPDATE INVENTORY
        SET
          name = ${item.name},
          category = ${item.category},
          quantity = ${item.quantity},
          note = ${item.note},
          entry_datetime = ${item.entryDateTime},
          image_path = ${item.imagePath}
        WHERE id = $invId
      """.update.apply()
    }

  def delete(itemId: Long): Unit =
    sql"DELETE FROM INVENTORY WHERE id = $itemId".update.apply()

  def findById(itemId: Long): Option[Inventory] =
    sql"SELECT * FROM INVENTORY WHERE id = $itemId"
      .map(rs => Inventory(
        id = Some(rs.long("id")),
        name = rs.string("name"),
        category = rs.string("category"),
        quantity = rs.int("quantity"),
        note = rs.stringOpt("note"),
        entryDateTime = rs.localDateTime("entry_datetime"),
        imagePath = rs.stringOpt("image_path")
      )).single.apply()

  def findAll(): List[Inventory] =
    sql"SELECT * FROM INVENTORY ORDER BY id ASC"
      .map(rs => Inventory(
        id = Some(rs.long("id")),
        name = rs.string("name"),
        category = rs.string("category"),
        quantity = rs.int("quantity"),
        note = rs.stringOpt("note"),
        entryDateTime = rs.localDateTime("entry_datetime"),
        imagePath = rs.stringOpt("image_path")
      )).list.apply()

  def findAllCategories(): List[String] =
    sql"SELECT DISTINCT category FROM INVENTORY"
      .map(_.string("category"))
      .list.apply()
