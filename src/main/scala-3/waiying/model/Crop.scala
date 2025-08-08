package waiying.model

import java.time.LocalDate
import scalikejdbc._

/**
 * The case class representing a single crop.
 * The instance methods (save, delete) use the companion object's methods.
 * The companion object handles all the direct database interactions.
 */
case class Crop(
                 id: String,
                 var name: String,
                 var plantingDate: LocalDate,
                 var wateringFrequencyDays: Int,
                 var harvestDate: LocalDate,
                 var fertilizerInfo: String,
                 var imagePath: Option[String],
                 var status: String
               ):
  def nextWateringDate: String =
    plantingDate.plusDays(wateringFrequencyDays).toString

  /**
   * Saves the current Crop instance to the database.
   * If a crop with the same ID already exists, it updates it.
   * Otherwise, it inserts a new crop.
   */
  def save(): Unit =
    if (Crop.findById(this.id).isDefined) {
      Crop.update(this)
      println(s"Updated crop: $name")
    } else {
      Crop.insert(this)
      println(s"Inserted new crop: $name")
    }

  /**
   * Deletes this Crop instance from the database.
   */
  def delete(): Unit =
    Crop.delete(this.id)
    println(s"Deleted crop: $name")


/**
 * Companion object for the Crop case class.
 * Contains methods for database interaction (CRUD operations) that
 * do not depend on a specific instance of a Crop.
 */
object Crop:
  // Use the implicit session from the Database utility object
  given AutoSession.type = AutoSession

  /**
   * Initializes the CROPS table in the database if it doesn't already exist.
   * This is the first thing that should be called on application startup.
   */
  def initializeTable(): Unit =
    if (!tableExists) {
      sql"""
        CREATE TABLE CROPS (
          id VARCHAR(255) NOT NULL PRIMARY KEY,
          name VARCHAR(255),
          planting_date DATE,
          watering_frequency_days INT,
          harvest_date DATE,
          fertilizer_info VARCHAR(255),
          image_path VARCHAR(255),
          status VARCHAR(50)
        )
      """.execute.apply()
    }

  /**
   * Helper method to check if the CROPS table exists.
   * @return true if the table exists, false otherwise.
   */
  def tableExists: Boolean =
    DB.getTable("CROPS") match {
      case Some(_) => true
      case None    => false
    }

  /**
   * Inserts a new Crop record into the CROPS table.
   * @param crop The Crop object to insert.
   */
  def insert(crop: Crop): Unit =
    sql"""
      INSERT INTO CROPS (
        id, name, planting_date, watering_frequency_days,
        harvest_date, fertilizer_info, image_path, status
      ) VALUES (
        ${crop.id}, ${crop.name}, ${crop.plantingDate}, ${crop.wateringFrequencyDays},
        ${crop.harvestDate}, ${crop.fertilizerInfo}, ${crop.imagePath}, ${crop.status}
      )
    """.update.apply()

  /**
   * Updates an existing Crop record in the CROPS table.
   * @param crop The Crop object with updated values.
   */
  def update(crop: Crop): Unit =
    sql"""
      UPDATE CROPS
      SET
        name = ${crop.name},
        planting_date = ${crop.plantingDate},
        watering_frequency_days = ${crop.wateringFrequencyDays},
        harvest_date = ${crop.harvestDate},
        fertilizer_info = ${crop.fertilizerInfo},
        image_path = ${crop.imagePath},
        status = ${crop.status}
      WHERE
        id = ${crop.id}
    """.update.apply()

  /**
   * Deletes a Crop record from the CROPS table by its ID.
   * @param cropId The ID of the crop to delete.
   */
  def delete(cropId: String): Unit =
    sql"DELETE FROM CROPS WHERE id = ${cropId}".update.apply()

  /**
   * Retrieves a single Crop from the CROPS table by its ID.
   * @param cropId The ID of the crop to retrieve.
   * @return An Option containing the Crop object if found, or None otherwise.
   */
  def findById(cropId: String): Option[Crop] =
    sql"SELECT * FROM CROPS WHERE id = ${cropId}"
      .map(rs => Crop(
        id = rs.string("id"),
        name = rs.string("name"),
        plantingDate = rs.localDate("planting_date"),
        wateringFrequencyDays = rs.int("watering_frequency_days"),
        harvestDate = rs.localDate("harvest_date"),
        fertilizerInfo = rs.string("fertilizer_info"),
        imagePath = rs.stringOpt("image_path"),
        status = rs.string("status")
      )).single.apply()

  /**
   * Retrieves all Crop records from the CROPS table.
   * @return A List of all Crop objects.
   */
  def findAll(): List[Crop] =
    sql"SELECT * FROM CROPS"
      .map(rs => Crop(
        id = rs.string("id"),
        name = rs.string("name"),
        plantingDate = rs.localDate("planting_date"),
        wateringFrequencyDays = rs.int("watering_frequency_days"),
        harvestDate = rs.localDate("harvest_date"),
        fertilizerInfo = rs.string("fertilizer_info"),
        imagePath = rs.stringOpt("image_path"),
        status = rs.string("status")
      )).list.apply()

  def findAllNames(): List[String] =
    sql"SELECT DISTINCT name FROM CROPS"
      .map(_.string("name"))
      .list
      .apply()