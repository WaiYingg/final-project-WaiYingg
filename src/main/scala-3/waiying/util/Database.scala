package waiying.util

import scalikejdbc.*
import waiying.model.{User, Crop,Task, Diary,Inventory, GardenPlot}

trait Database:
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"
  val dbURL = "jdbc:derby:myDB;create=true"

  // Load driver
  Class.forName(derbyDriverClassname)

  // Setup connection pool
  ConnectionPool.singleton(dbURL, "me", "mine")

  // Implicit session
  given AutoSession.type = AutoSession

object Database extends Database:
  /**
   * Sets up the database by initializing tables if they don't exist.
   * This method ensures all required tables are present.
   */
  def setupDB(): Unit =
    if !hasDBInitialized then
      // Initialize only the tables that are missing.
      // This is a robust approach to handle partial initialization.
      if (!tableExists("USERS")) {
        User.initializeTable()
      }
      if (!tableExists("CROPS")) {
        Crop.initializeTable()
      }
      if (!tableExists("TASKS")) {
        Task.initializeTable()
      }
      if (!tableExists("DIARY")) {
        Diary.initializeTable()
      }
      if (!tableExists("INVENTORY")) {
        Inventory.initializeTable()
      }
      if (!tableExists("GARDENPLOT")) {
        GardenPlot.initializeTable()
      }

  /**
   * Checks if the database has been fully initialized by confirming
   * the presence of all required tables.
   * @return true if both the "USERS" and "CROPS" tables exist, false otherwise.
   */
  def hasDBInitialized: Boolean =
    tableExists("USERS") && tableExists("CROPS")&& tableExists("TASKS")&& tableExists("DIARY")&& tableExists("INVENTORY")&& tableExists("GARDENPLOT")

  /**
   * Utility function to check if a specific table exists in the database.
   * @param tableName The name of the table to check.
   * @return true if the table exists, false otherwise.
   */
  private def tableExists(tableName: String): Boolean =
    DB.getTable(tableName).isDefined
