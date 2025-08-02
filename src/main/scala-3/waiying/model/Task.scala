package waiying.model

import java.time.LocalDateTime
import java.util.UUID
import scalikejdbc._

/**
 * The case class representing a single task.
 * The instance methods (save, delete) use the companion object's methods.
 * The companion object handles all the direct database interactions.
 */
case class Task(
                 id: String = UUID.randomUUID().toString,
                 var taskType: String,
                 var plantName: String,
                 var instructions: String,
                 var notes: String,
                 var isCompleted: Boolean = false,
                 var scheduledDateTime: LocalDateTime = LocalDateTime.now(),
                 var isNotificationEnabled: Boolean = false
               ) {

  /**
   * Saves the current Task instance to the database.
   * If a task with the same ID already exists, it updates it.
   * Otherwise, it inserts a new task.
   */
  def save(): Unit =
    if (Task.findById(this.id).isDefined) {
      Task.update(this)
      println(s"Updated task: $taskType for $plantName")
    } else {
      Task.insert(this)
      println(s"Inserted new task: $taskType for $plantName")
    }

  /**
   * Deletes this Task instance from the database.
   */
  def delete(): Unit =
    Task.delete(this.id)
    println(s"Deleted task: $taskType for $plantName")
}

/**
 * Companion object for the Task case class.
 * Contains methods for database interaction (CRUD operations) that
 * do not depend on a specific instance of a Task.
 */
object Task {
  // Use the implicit session from the Database utility object
  given AutoSession.type = AutoSession

  /**
   * Initializes the TASKS table in the database if it doesn't already exist.
   * This is the first thing that should be called on application startup.
   */
  def initializeTable(): Unit =
    if (!tableExists) {
      sql"""
        CREATE TABLE TASKS (
          id VARCHAR(255) NOT NULL PRIMARY KEY,
          task_type VARCHAR(255) NOT NULL,
          plant_name VARCHAR(255) NOT NULL,
          instructions VARCHAR(32672), -- FIX: Replaced TEXT with VARCHAR(32672) for Derby compatibility
          notes VARCHAR(32672),       -- FIX: Replaced TEXT with VARCHAR(32672) for Derby compatibility
          is_completed BOOLEAN NOT NULL,
          scheduled_date_time TIMESTAMP NOT NULL,
          is_notification_enabled BOOLEAN NOT NULL
        )
      """.execute.apply()
    }

  /**
   * Helper method to check if the TASKS table exists.
   * @return true if the table exists, false otherwise.
   */
  def tableExists: Boolean =
    DB.getTable("TASKS") match {
      case Some(_) => true
      case None    => false
    }

  /**
   * Inserts a new Task record into the TASKS table.
   * @param task The Task object to insert.
   */
  def insert(task: Task): Unit =
    sql"""
      INSERT INTO TASKS (
        id, task_type, plant_name, instructions,
        notes, is_completed, scheduled_date_time, is_notification_enabled
      ) VALUES (
        ${task.id}, ${task.taskType}, ${task.plantName}, ${task.instructions},
        ${task.notes}, ${task.isCompleted}, ${task.scheduledDateTime}, ${task.isNotificationEnabled}
      )
    """.update.apply()

  /**
   * Updates an existing Task record in the TASKS table.
   * @param task The Task object with updated values.
   */
  def update(task: Task): Unit =
    sql"""
      UPDATE TASKS
      SET
        task_type = ${task.taskType},
        plant_name = ${task.plantName},
        instructions = ${task.instructions},
        notes = ${task.notes},
        is_completed = ${task.isCompleted},
        scheduled_date_time = ${task.scheduledDateTime},
        is_notification_enabled = ${task.isNotificationEnabled}
      WHERE
        id = ${task.id}
    """.update.apply()

  /**
   * Deletes a Task record from the TASKS table by its ID.
   * @param taskId The ID of the task to delete.
   */
  def delete(taskId: String): Unit =
    sql"DELETE FROM TASKS WHERE id = ${taskId}".update.apply()

  /**
   * Retrieves a single Task from the TASKS table by its ID.
   * @param taskId The ID of the task to retrieve.
   * @return An Option containing the Task object if found, or None otherwise.
   */
  def findById(taskId: String): Option[Task] =
    sql"SELECT * FROM TASKS WHERE id = ${taskId}"
      .map(rs => Task(
        id = rs.string("id"),
        taskType = rs.string("task_type"),
        plantName = rs.string("plant_name"),
        instructions = rs.string("instructions"),
        notes = rs.string("notes"),
        isCompleted = rs.boolean("is_completed"),
        scheduledDateTime = rs.localDateTime("scheduled_date_time"),
        isNotificationEnabled = rs.boolean("is_notification_enabled")
      )).single.apply()

  /**
   * Retrieves all Task records from the TASKS table.
   * @return A List of all Task objects.
   */
  def findAll(): List[Task] =
    sql"SELECT * FROM TASKS"
      .map(rs => Task(
        id = rs.string("id"),
        taskType = rs.string("task_type"),
        plantName = rs.string("plant_name"),
        instructions = rs.string("instructions"),
        notes = rs.string("notes"),
        isCompleted = rs.boolean("is_completed"),
        scheduledDateTime = rs.localDateTime("scheduled_date_time"),
        isNotificationEnabled = rs.boolean("is_notification_enabled")
      )).list.apply()
}
