package waiying.model

import java.time.LocalDate
import scalafx.collections.ObservableBuffer
import scalikejdbc._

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

  private val gardenPlots: ObservableBuffer[GardenPlot] = ObservableBuffer[GardenPlot]()

  // Getter to access garden plots
  def getGardenPlots: ObservableBuffer[GardenPlot] = gardenPlots

  // Add a plot to this crop (avoid duplicates)
  def addGardenPlot(plot: GardenPlot): Unit =
    if (!gardenPlots.contains(plot)) gardenPlots += plot

  // Remove a plot from this crop
  def removeGardenPlot(plot: GardenPlot): Unit =
    gardenPlots -= plot

  def wateringFrequency: Int =
    wateringFrequencyDays

  def save(): Unit =
    if (Crop.findById(this.id).isDefined) {
      Crop.update(this)
      println(s"Updated crop: $name")
    } else {
      Crop.insert(this)
      println(s"Inserted new crop: $name")
    }

  def delete(): Unit =
    Crop.delete(this.id)
    println(s"Deleted crop: $name")


object Crop:
  given AutoSession.type = AutoSession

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

  def tableExists: Boolean =
    DB.getTable("CROPS") match {
      case Some(_) => true
      case None    => false
    }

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

  def delete(cropId: String): Unit =
    sql"DELETE FROM CROPS WHERE id = ${cropId}".update.apply()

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
