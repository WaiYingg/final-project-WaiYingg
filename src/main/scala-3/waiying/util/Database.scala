package waiying.util

import scalikejdbc.*
import waiying.model.{User, Crop,Task, Diary,Inventory, GardenPlot}

trait Database:
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"
  val dbURL = "jdbc:derby:myDB;create=true"


  Class.forName(derbyDriverClassname)

  
  ConnectionPool.singleton(dbURL, "me", "mine")

 
  given AutoSession.type = AutoSession

object Database extends Database:
 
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

 
  def hasDBInitialized: Boolean =
    tableExists("USERS") && tableExists("CROPS")&& tableExists("TASKS")&& tableExists("DIARY")&& tableExists("INVENTORY")&& tableExists("GARDENPLOT")

  private def tableExists(tableName: String): Boolean =
    DB.getTable(tableName).isDefined
