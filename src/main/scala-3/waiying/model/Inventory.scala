package waiying.model

import java.time.LocalDateTime
import scalikejdbc._

abstract class InventoryBase(
                              val id: Option[Long],
                              val name: String,
                              val quantity: Int,
                              val entryDateTime: LocalDateTime,
                              val imagePath: Option[String]
                            ) {
  val category: String

  def save(): InventoryBase = {
    id match {
      case Some(_) =>
        println(s"[UPDATE] Updating inventory with ID: ${id.get}")
        Inventory.update(this)
        this
      case None =>
        println("[INSERT] Inserting new inventory")
        Inventory.insert(this)
    }
  }

  def delete(): Unit = {
    id.foreach { invId =>
      println(s"[DELETE] Deleting inventory with ID: $invId")
      Inventory.delete(invId)
    }
  }
}


case class SeedInventory(
                          override val id: Option[Long] = None,
                          override val name: String,
                          override val quantity: Int,
                          override val entryDateTime: LocalDateTime = LocalDateTime.now(),
                          override val imagePath: Option[String] = None
                        ) extends InventoryBase(id, name, quantity, entryDateTime, imagePath) {
  override val category: String = "Seeds"
}

case class FertilizerInventory(
                                override val id: Option[Long] = None,
                                override val name: String,
                                override val quantity: Int,
                                override val entryDateTime: LocalDateTime = LocalDateTime.now(),
                                override val imagePath: Option[String] = None
                              ) extends InventoryBase(id, name, quantity, entryDateTime, imagePath) {
  override val category: String = "Fertilizer"
}

case class PesticideInventory(
                               override val id: Option[Long] = None,
                               override val name: String,
                               override val quantity: Int,
                               override val entryDateTime: LocalDateTime = LocalDateTime.now(),
                               override val imagePath: Option[String] = None
                             ) extends InventoryBase(id, name, quantity, entryDateTime, imagePath) {
  override val category: String = "Pesticide"
}

case class ToolsInventory(
                           override val id: Option[Long] = None,
                           override val name: String,
                           override val quantity: Int,
                           override val entryDateTime: LocalDateTime = LocalDateTime.now(),
                           override val imagePath: Option[String] = None
                         ) extends InventoryBase(id, name, quantity, entryDateTime, imagePath) {
  override val category: String = "Tools & Equipment"
}

case class HarvestedProduceInventory(
                                      override val id: Option[Long] = None,
                                      override val name: String,
                                      override val quantity: Int,
                                      override val entryDateTime: LocalDateTime = LocalDateTime.now(),
                                      override val imagePath: Option[String] = None
                                    ) extends InventoryBase(id, name, quantity, entryDateTime, imagePath) {
  override val category: String = "Harvested Produce"
}


object Inventory {
  given AutoSession.type = AutoSession

  def initializeTable(): Unit = {
    if (!tableExists) {
      sql"""
        CREATE TABLE INVENTORY (
          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
          category VARCHAR(255) NOT NULL,
          name VARCHAR(255) NOT NULL,
          quantity INT NOT NULL,
          entry_datetime TIMESTAMP NOT NULL,
          image_path VARCHAR(255)
        )
      """.execute.apply()
      println("[INIT] Created INVENTORY table.")
    }
  }

  def tableExists: Boolean =
    DB.getTable("INVENTORY").isDefined

  def insert(item: InventoryBase): InventoryBase = {
    val generatedId = sql"""
      INSERT INTO INVENTORY (
        category, name, quantity, entry_datetime, image_path
      ) VALUES (
        ${item.category}, ${item.name}, ${item.quantity},
        ${item.entryDateTime}, ${item.imagePath}
      )
    """.updateAndReturnGeneratedKey.apply()

    createInstance(item.category, Some(generatedId), item.name, item.quantity, item.entryDateTime, item.imagePath)
  }

  def update(item: InventoryBase): Unit = {
    item.id.foreach { invId =>
      sql"""
        UPDATE INVENTORY
        SET
          category = ${item.category},
          name = ${item.name},
          quantity = ${item.quantity},
          entry_datetime = ${item.entryDateTime},
          image_path = ${item.imagePath}
        WHERE id = $invId
      """.update.apply()
    }
  }

  def delete(itemId: Long): Unit =
    sql"DELETE FROM INVENTORY WHERE id = $itemId".update.apply()

  def findById(itemId: Long): Option[InventoryBase] =
    sql"SELECT * FROM INVENTORY WHERE id = $itemId"
      .map(mapFromResultSet)
      .single.apply()

  def findAll(): List[InventoryBase] =
    sql"SELECT * FROM INVENTORY ORDER BY id ASC"
      .map(mapFromResultSet)
      .list.apply()

  def findAllCategories(): List[String] =
    sql"SELECT DISTINCT category FROM INVENTORY"
      .map(_.string("category"))
      .list.apply()

  private def mapFromResultSet(rs: WrappedResultSet): InventoryBase = {
    val category = rs.string("category")
    createInstance(
      category,
      Some(rs.long("id")),
      rs.string("name"),
      rs.int("quantity"),
      rs.localDateTime("entry_datetime"),
      rs.stringOpt("image_path")
    )
  }

  private def createInstance(
                              category: String,
                              id: Option[Long],
                              name: String,
                              quantity: Int,
                              entryDateTime: LocalDateTime,
                              imagePath: Option[String]
                            ): InventoryBase = {
    category match {
      case "Seeds"               => SeedInventory(id, name, quantity, entryDateTime, imagePath)
      case "Fertilizer"          => FertilizerInventory(id, name, quantity, entryDateTime, imagePath)
      case "Pesticide"           => PesticideInventory(id, name, quantity, entryDateTime, imagePath)
      case "Tools & Equipment"   => ToolsInventory(id, name, quantity, entryDateTime, imagePath)
      case "Harvested Produce"   => HarvestedProduceInventory(id, name, quantity, entryDateTime, imagePath)
      case _ => throw new IllegalArgumentException(s"Unknown inventory category: $category")
    }
  }
}
