package waiying.model

import java.time.LocalDateTime
import scalikejdbc._

abstract class Task(
                     val id: Option[Long],
                     val plantName: String,
                     val instructions: String,
                     val notes: String,
                     val isCompleted: Boolean,
                     val scheduledDateTime: LocalDateTime,
                     val completedTime: Option[LocalDateTime],
                     val isNotificationEnabled: Boolean
                   ) {
  val taskType: String

  def save(): Task = {
    id match {
      case Some(_) =>
        println(s"[UPDATE] Updating task with ID: ${id.get}")
        Task.update(this)
        this
      case None =>
        println("[INSERT] Inserting new task")
        Task.insert(this)
    }
  }

  def delete(): Unit = {
    id.foreach { taskId =>
      println(s"[DELETE] Deleting task with ID: $taskId")
      Task.delete(taskId)
    }
  }
}

case class WateringTask(
                         override val id: Option[Long] = None,
                         override val plantName: String,
                         override val instructions: String,
                         override val notes: String,
                         override val isCompleted: Boolean = false,
                         override val scheduledDateTime: LocalDateTime = LocalDateTime.now(),
                         override val completedTime: Option[LocalDateTime] = None,
                         override val isNotificationEnabled: Boolean = false
                       ) extends Task(id, plantName, instructions, notes, isCompleted, scheduledDateTime, completedTime, isNotificationEnabled) {
  override val taskType: String = "Watering"
}

case class FertilizingTask(
                            override val id: Option[Long] = None,
                            override val plantName: String,
                            override val instructions: String,
                            override val notes: String,
                            override val isCompleted: Boolean = false,
                            override val scheduledDateTime: LocalDateTime = LocalDateTime.now(),
                            override val completedTime: Option[LocalDateTime] = None,
                            override val isNotificationEnabled: Boolean = false
                          ) extends Task(id, plantName, instructions, notes, isCompleted, scheduledDateTime, completedTime, isNotificationEnabled) {
  override val taskType: String = "Fertilizing"
}

case class PruningTask(
                        override val id: Option[Long] = None,
                        override val plantName: String,
                        override val instructions: String,
                        override val notes: String,
                        override val isCompleted: Boolean = false,
                        override val scheduledDateTime: LocalDateTime = LocalDateTime.now(),
                        override val completedTime: Option[LocalDateTime] = None,
                        override val isNotificationEnabled: Boolean = false
                      ) extends Task(id, plantName, instructions, notes, isCompleted, scheduledDateTime, completedTime, isNotificationEnabled) {
  override val taskType: String = "Pruning"
}

case class HarvestingTask(
                           override val id: Option[Long] = None,
                           override val plantName: String,
                           override val instructions: String,
                           override val notes: String,
                           override val isCompleted: Boolean = false,
                           override val scheduledDateTime: LocalDateTime = LocalDateTime.now(),
                           override val completedTime: Option[LocalDateTime] = None,
                           override val isNotificationEnabled: Boolean = false
                         ) extends Task(id, plantName, instructions, notes, isCompleted, scheduledDateTime, completedTime, isNotificationEnabled) {
  override val taskType: String = "Harvesting"
}

object Task {
  given AutoSession.type = AutoSession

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

  def tableExists: Boolean =
    DB.getTable("TASKS").isDefined

  def insert(task: Task): Task = {
    val generatedId = sql"""
      INSERT INTO TASKS (
        task_type, plant_name, instructions,
        notes, is_completed, scheduled_date_time, completed_time, is_notification_enabled
      ) VALUES (
        ${task.taskType}, ${task.plantName}, ${task.instructions},
        ${task.notes}, ${task.isCompleted}, ${task.scheduledDateTime}, ${task.completedTime}, ${task.isNotificationEnabled}
      )
    """.updateAndReturnGeneratedKey.apply()

    task.taskType match {
      case "Watering" =>
        WateringTask(
          id = Some(generatedId),
          plantName = task.plantName,
          instructions = task.instructions,
          notes = task.notes,
          isCompleted = task.isCompleted,
          scheduledDateTime = task.scheduledDateTime,
          completedTime = task.completedTime,
          isNotificationEnabled = task.isNotificationEnabled
        )
      case "Fertilizing" =>
        FertilizingTask(
          id = Some(generatedId),
          plantName = task.plantName,
          instructions = task.instructions,
          notes = task.notes,
          isCompleted = task.isCompleted,
          scheduledDateTime = task.scheduledDateTime,
          completedTime = task.completedTime,
          isNotificationEnabled = task.isNotificationEnabled
        )
      case "Pruning" =>
        PruningTask(
          id = Some(generatedId),
          plantName = task.plantName,
          instructions = task.instructions,
          notes = task.notes,
          isCompleted = task.isCompleted,
          scheduledDateTime = task.scheduledDateTime,
          completedTime = task.completedTime,
          isNotificationEnabled = task.isNotificationEnabled
        )
      case "Harvesting" =>
        HarvestingTask(
          id = Some(generatedId),
          plantName = task.plantName,
          instructions = task.instructions,
          notes = task.notes,
          isCompleted = task.isCompleted,
          scheduledDateTime = task.scheduledDateTime,
          completedTime = task.completedTime,
          isNotificationEnabled = task.isNotificationEnabled
        )
      case _ => throw new IllegalArgumentException(s"Unknown task type: ${task.taskType}")
    }
  }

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

  def delete(taskId: Long): Unit =
    sql"DELETE FROM TASKS WHERE id = $taskId".update.apply()

  def findById(taskId: Long): Option[Task] =
    sql"SELECT * FROM TASKS WHERE id = $taskId"
      .map(rs => mapTaskFromResultSet(rs))
      .single.apply()

  def findAll(): List[Task] =
    sql"SELECT * FROM TASKS ORDER BY id ASC"
      .map(rs => mapTaskFromResultSet(rs))
      .list.apply()

  private def mapTaskFromResultSet(rs: WrappedResultSet): Task = {
    val taskType = rs.string("task_type")
    taskType match {
      case "Watering" =>
        WateringTask(
          id = Some(rs.long("id")),
          plantName = rs.string("plant_name"),
          instructions = rs.string("instructions"),
          notes = rs.string("notes"),
          isCompleted = rs.boolean("is_completed"),
          scheduledDateTime = rs.localDateTime("scheduled_date_time"),
          completedTime = rs.localDateTimeOpt("completed_time"),
          isNotificationEnabled = rs.boolean("is_notification_enabled")
        )
      case "Fertilizing" =>
        FertilizingTask(
          id = Some(rs.long("id")),
          plantName = rs.string("plant_name"),
          instructions = rs.string("instructions"),
          notes = rs.string("notes"),
          isCompleted = rs.boolean("is_completed"),
          scheduledDateTime = rs.localDateTime("scheduled_date_time"),
          completedTime = rs.localDateTimeOpt("completed_time"),
          isNotificationEnabled = rs.boolean("is_notification_enabled")
        )
      case "Pruning" =>
        PruningTask(
          id = Some(rs.long("id")),
          plantName = rs.string("plant_name"),
          instructions = rs.string("instructions"),
          notes = rs.string("notes"),
          isCompleted = rs.boolean("is_completed"),
          scheduledDateTime = rs.localDateTime("scheduled_date_time"),
          completedTime = rs.localDateTimeOpt("completed_time"),
          isNotificationEnabled = rs.boolean("is_notification_enabled")
        )
      case "Harvesting" =>
        HarvestingTask(
          id = Some(rs.long("id")),
          plantName = rs.string("plant_name"),
          instructions = rs.string("instructions"),
          notes = rs.string("notes"),
          isCompleted = rs.boolean("is_completed"),
          scheduledDateTime = rs.localDateTime("scheduled_date_time"),
          completedTime = rs.localDateTimeOpt("completed_time"),
          isNotificationEnabled = rs.boolean("is_notification_enabled")
        )
      case _ =>
        throw new IllegalArgumentException(s"Unknown task type found in database: $taskType")
    }
  }
}
