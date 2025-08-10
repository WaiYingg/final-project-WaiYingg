package waiying.model

import java.time.LocalDateTime
import scalikejdbc._

/**
 * Represents a single planted crop in a specific garden cell.
 */
case class GardenPlot(
                       id: String,
                       xPosition: Int,
                       yPosition: Int,
                       cropName: String,
                       plantedAt: LocalDateTime = LocalDateTime.now()
                     ):
  /**
   * Saves the current GardenPlot instance to the database.
   * Updates if it exists, inserts if new.
   */
  def save(): Unit =
    if (GardenPlot.findById(this.id).isDefined) {
      GardenPlot.update(this)
      println(s"Updated garden plot at ($xPosition, $yPosition) with crop: $cropName")
    } else {
      GardenPlot.insert(this)
      println(s"Inserted new garden plot at ($xPosition, $yPosition) with crop: $cropName")
    }

  /**
   * Deletes this GardenPlot from the database.
   */
  def delete(): Unit =
    GardenPlot.delete(this.id)
    println(s"Deleted garden plot at ($xPosition, $yPosition)")

/**
 * Companion object for GardenPlot for database CRUD operations.
 */
object GardenPlot:
  given AutoSession.type = AutoSession

  def initializeTable(): Unit =
    if (!tableExists) {
      sql"""
        CREATE TABLE GARDEN_PLOT (
          id VARCHAR(255) NOT NULL PRIMARY KEY,
          x_position INT NOT NULL,
          y_position INT NOT NULL,
          crop_name VARCHAR(255) NOT NULL,
          planted_at TIMESTAMP
        )
      """.execute.apply()
    }

  def tableExists: Boolean =
    DB.getTable("GARDEN_PLOT") match
      case Some(_) => true
      case None    => false

  def insert(plot: GardenPlot): Unit =
    sql"""
      INSERT INTO GARDEN_PLOT (
        id, x_position, y_position, crop_name, planted_at
      ) VALUES (
        ${plot.id}, ${plot.xPosition}, ${plot.yPosition}, ${plot.cropName}, ${plot.plantedAt}
      )
    """.update.apply()

  def update(plot: GardenPlot): Unit =
    sql"""
      UPDATE GARDEN_PLOT
      SET
        x_position = ${plot.xPosition},
        y_position = ${plot.yPosition},
        crop_name = ${plot.cropName},
        planted_at = ${plot.plantedAt}
      WHERE id = ${plot.id}
    """.update.apply()

  def delete(plotId: String): Unit =
    sql"DELETE FROM GARDEN_PLOT WHERE id = ${plotId}".update.apply()

  def findById(plotId: String): Option[GardenPlot] =
    sql"SELECT * FROM GARDEN_PLOT WHERE id = ${plotId}"
      .map(rs => GardenPlot(
        id = rs.string("id"),
        xPosition = rs.int("x_position"),
        yPosition = rs.int("y_position"),
        cropName = rs.string("crop_name"),
        plantedAt = rs.localDateTime("planted_at")
      )).single.apply()

  def findAll(): List[GardenPlot] =
    sql"SELECT * FROM GARDEN_PLOT"
      .map(rs => GardenPlot(
        id = rs.string("id"),
        xPosition = rs.int("x_position"),
        yPosition = rs.int("y_position"),
        cropName = rs.string("crop_name"),
        plantedAt = rs.localDateTime("planted_at")
      )).list.apply()
