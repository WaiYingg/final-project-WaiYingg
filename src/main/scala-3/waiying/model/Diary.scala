package waiying.model

import java.time.LocalDateTime
import scalikejdbc._
import java.util.UUID

/**
 * The case class representing a single diary entry.
 * The instance methods (save, delete) use the companion object's methods.
 * The companion object handles all the direct database interactions.
 */
case class Diary(
                  id: String,
                  var cropName: String,
                  var dateTime: LocalDateTime,
                  var tag: String,
                  var condition: String,
                  var note: String,
                  var imagePath: Option[String]
                ):
  /**
   * Saves the current Diary instance to the database.
   * If a diary with the same ID already exists, it updates it.
   * Otherwise, it inserts a new diary.
   */
  def save(): Unit =
    if (Diary.findById(this.id).isDefined) {
      Diary.update(this)
      println(s"Updated diary entry for: $cropName on $dateTime")
    } else {
      Diary.insert(this)
      println(s"Inserted new diary entry for: $cropName on $dateTime")
    }

  /**
   * Deletes this Diary instance from the database.
   */
  def delete(): Unit =
    Diary.delete(this.id)
    println(s"Deleted diary entry for: $cropName on $dateTime")

/**
 * Companion object for the Diary case class.
 * Contains methods for database interaction (CRUD operations) that
 * do not depend on a specific instance of a Diary.
 */
object Diary:
  // Use the implicit session from the Database utility object
  given AutoSession.type = AutoSession

  /**
   * Initializes the DIARIES table in the database if it doesn't already exist.
   * This is the first thing that should be called on application startup.
   */
  def initializeTable(): Unit =
    if (!tableExists) {
      sql"""
        CREATE TABLE DIARIES (
          id VARCHAR(255) NOT NULL PRIMARY KEY,
          crop_name VARCHAR(255),
          date_time TIMESTAMP,
          tag VARCHAR(255),
          condition VARCHAR(50),
          note VARCHAR(1000),
          image_path VARCHAR(255)
        )
      """.execute.apply()
    }

  /**
   * Helper method to check if the DIARIES table exists.
   * @return true if the table exists, false otherwise.
   */
  def tableExists: Boolean =
    DB.getTable("DIARIES") match {
      case Some(_) => true
      case None    => false
    }

  /**
   * Inserts a new Diary record into the DIARIES table.
   * @param diary The Diary object to insert.
   */
  def insert(diary: Diary): Unit =
    sql"""
      INSERT INTO DIARIES (
        id, crop_name, date_time, tag, condition, note, image_path
      ) VALUES (
        ${diary.id}, ${diary.cropName}, ${diary.dateTime}, ${diary.tag},
        ${diary.condition}, ${diary.note}, ${diary.imagePath}
      )
    """.update.apply()

  /**
   * Updates an existing Diary record in the DIARIES table.
   * @param diary The Diary object with updated values.
   */
  def update(diary: Diary): Unit =
    sql"""
      UPDATE DIARIES
      SET
        crop_name = ${diary.cropName},
        date_time = ${diary.dateTime},
        tag = ${diary.tag},
        condition = ${diary.condition},
        note = ${diary.note},
        image_path = ${diary.imagePath}
      WHERE
        id = ${diary.id}
    """.update.apply()

  /**
   * Deletes a Diary record from the DIARIES table by its ID.
   * @param diaryId The ID of the diary to delete.
   */
  def delete(diaryId: String): Unit =
    sql"DELETE FROM DIARIES WHERE id = ${diaryId}".update.apply()

  /**
   * Retrieves a single Diary from the DIARIES table by its ID.
   * @param diaryId The ID of the diary to retrieve.
   * @return An Option containing the Diary object if found, or None otherwise.
   */
  def findById(diaryId: String): Option[Diary] =
    sql"SELECT * FROM DIARIES WHERE id = ${diaryId}"
      .map(rs => Diary(
        id = rs.string("id"),
        cropName = rs.string("crop_name"),
        dateTime = rs.localDateTime("date_time"),
        tag = rs.string("tag"),
        condition = rs.string("condition"),
        note = rs.string("note"),
        imagePath = rs.stringOpt("image_path")
      )).single.apply()

  /**
   * Retrieves all Diary records from the DIARIES table.
   * @return A List of all Diary objects.
   */
  def findAll(): List[Diary] =
    sql"SELECT * FROM DIARIES"
      .map(rs => Diary(
        id = rs.string("id"),
        cropName = rs.string("crop_name"),
        dateTime = rs.localDateTime("date_time"),
        tag = rs.string("tag"),
        condition = rs.string("condition"),
        note = rs.string("note"),
        imagePath = rs.stringOpt("image_path")
      )).list.apply()

  /**
   * Retrieves all Diary records for a specific crop name.
   * @param cropName The name of the crop to filter by.
   * @return A List of all Diary objects for the given crop.
   */
  def findByCropName(cropName: String): List[Diary] =
    sql"SELECT * FROM DIARIES WHERE crop_name = ${cropName}"
      .map(rs => Diary(
        id = rs.string("id"),
        cropName = rs.string("crop_name"),
        dateTime = rs.localDateTime("date_time"),
        tag = rs.string("tag"),
        condition = rs.string("condition"),
        note = rs.string("note"),
        imagePath = rs.stringOpt("image_path")
      )).list.apply()