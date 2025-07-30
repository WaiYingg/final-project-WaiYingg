package waiying.model

import java.time.LocalDate
import scala.util.Random // For generating simple IDs

/**
 * Represents a single crop entry in the farming system.
 * @param id A unique identifier for the crop.
 * @param name The name of the crop (e.g., "Lettuce", "Tomato").
 * @param plantingDate The date the crop was planted.
 * @param harvestDate The estimated or actual harvest date.
 * @param wateringFrequencyDays How often the crop needs watering, in days.
 * @param fertilizerInfo Any specific notes about fertilizer.
 * @param imageUrl Optional URL or path to an image of the crop.
 * @param status The current health status of the crop (e.g., "Healthy", "Needs Water", "Overdue").
 */
case class Crop(
                 id: String = Random.alphanumeric.take(8).mkString, // Simple random ID generation
                 name: String,
                 plantingDate: LocalDate,
                 harvestDate: LocalDate,
                 wateringFrequencyDays: Int,
                 fertilizerInfo: String,
                 imageUrl: Option[String] = None,
                 status: String = "Healthy" // Default status
               )
