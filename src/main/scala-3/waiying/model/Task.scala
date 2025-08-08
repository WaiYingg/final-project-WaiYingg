package waiying.model

import java.time.LocalDateTime
import scalikejdbc._

case class Task(
                 var id: Option[Long] = None,
                 var taskType: String,
                 var plantName: String,
                 var instructions: String,
                 var notes: String,
                 var isCompleted: Boolean = false,
                 var scheduledDateTime: LocalDateTime = LocalDateTime.now(),
                 var completedTime: Option[LocalDateTime] = None,
                 var isNotificationEnabled: Boolean = false
               ) {

  /** Saves the current Task instance to the database.
   * If a task with the same ID already exists, it updates it.
   * Otherwise, it inserts a new task.
   */
  def save(): Unit = {
    id match {
      case Some(_) =>
        println(s"[UPDATE] Updating task with ID: ${id.get}")
        Task.update(this)
      case None =>
        println("[INSERT] Inserting new task")
        Task.insert(this)
    }
  }

  /** Deletes this Task instance from the database. */
  def delete(): Unit = {
    id.foreach { taskId =>
      println(s"[DELETE] Deleting task with ID: $taskId")
      Task.delete(taskId)
    }
  }
}

object Task {
  given AutoSession.type = AutoSession

  /** Initializes the TASKS table. Should be called once at app start. */
  def initializeTable(): Unit = {
    if (!tableExists) {
      sql"""
        CREATE TABLE TASKS (
          id BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1) PRIMARY KEY,
          task_type VARCHAR(255) NOT NULL,
          plant_name VARCHAR(255) NOT NULL,
          instructions VARCHAR(32672),
          notes VARCHAR(32672),
          is_completed BOOLEAN NOT NULL,
          scheduled_date_time TIMESTAMP NOT NULL,
          completed_time TIMESTAMP,
          is_notification_enabled BOOLEAN NOT NULL
        )
      """.execute.apply()
      println("[INIT] Created TASKS table.")
    }
  }

  /** Checks if the TASKS table exists. */
  def tableExists: Boolean =
    DB.getTable("TASKS").isDefined

  /** Inserts a new task. Sets the generated ID back into the object. */
  def insert(task: Task): Unit = {
    val generatedId = sql"""
      INSERT INTO TASKS (
        task_type, plant_name, instructions,
        notes, is_completed, scheduled_date_time, completed_time, is_notification_enabled
      ) VALUES (
        ${task.taskType}, ${task.plantName}, ${task.instructions},
        ${task.notes}, ${task.isCompleted}, ${task.scheduledDateTime}, ${task.completedTime}, ${task.isNotificationEnabled}
      )
    """.updateAndReturnGeneratedKey.apply()

    task.id = Some(generatedId)
    println(s"[INSERT] New task assigned ID: $generatedId")
  }

  /** Updates an existing task. */
  def update(task: Task): Unit = {
    task.id.foreach { taskId =>
      sql"""
        UPDATE TASKS
        SET
          task_type = ${task.taskType},
          plant_name = ${task.plantName},
          instructions = ${task.instructions},
          notes = ${task.notes},
          is_completed = ${task.isCompleted},
          scheduled_date_time = ${task.scheduledDateTime},
          completed_time = ${task.completedTime},
          is_notification_enabled = ${task.isNotificationEnabled}
        WHERE id = $taskId
      """.update.apply()
    }
  }

  /** Deletes a task by its ID. */
  def delete(taskId: Long): Unit =
    sql"DELETE FROM TASKS WHERE id = $taskId".update.apply()

  /** Finds a task by ID. */
  def findById(taskId: Long): Option[Task] =
    sql"SELECT * FROM TASKS WHERE id = $taskId"
      .map(rs => Task(
        id = Some(rs.long("id")),
        taskType = rs.string("task_type"),
        plantName = rs.string("plant_name"),
        instructions = rs.string("instructions"),
        notes = rs.string("notes"),
        isCompleted = rs.boolean("is_completed"),
        scheduledDateTime = rs.localDateTime("scheduled_date_time"),
        completedTime = rs.localDateTimeOpt("completed_time"),
        isNotificationEnabled = rs.boolean("is_notification_enabled")
      )).single.apply()

  /** Returns all tasks. */
  def findAll(): List[Task] =
    sql"SELECT * FROM TASKS ORDER BY id ASC"
      .map(rs => Task(
        id = Some(rs.long("id")),
        taskType = rs.string("task_type"),
        plantName = rs.string("plant_name"),
        instructions = rs.string("instructions"),
        notes = rs.string("notes"),
        isCompleted = rs.boolean("is_completed"),
        scheduledDateTime = rs.localDateTime("scheduled_date_time"),
        completedTime = rs.localDateTimeOpt("completed_time"),
        isNotificationEnabled = rs.boolean("is_notification_enabled")
      )).list.apply()
}