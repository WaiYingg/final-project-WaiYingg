package waiying.model

import java.time.LocalDateTime
import scalikejdbc._

case class Diary(
                  id: String,
                  var cropName: String,
                  var dateTime: LocalDateTime,
                  var tag: String,
                  var condition: String,
                  var note: String,
                  var imagePath: Option[String]
                ):
  
  def save(): Unit =
    if (Diary.findById(this.id).isDefined) {
      Diary.update(this)
      println(s"Updated diary entry for: $cropName on $dateTime")
    } else {
      Diary.insert(this)
      println(s"Inserted new diary entry for: $cropName on $dateTime")
    }

  def delete(): Unit =
    Diary.delete(this.id)
    println(s"Deleted diary entry for: $cropName on $dateTime")


object Diary:
  given AutoSession.type = AutoSession
  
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
          image_path VARCHAR(1024)
        )
      """.execute.apply()
    }

  
  def tableExists: Boolean =
    DB.getTable("DIARIES") match {
      case Some(_) => true
      case None    => false
    }

  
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

 
  def delete(diaryId: String): Unit =
    sql"DELETE FROM DIARIES WHERE id = ${diaryId}".update.apply()

 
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