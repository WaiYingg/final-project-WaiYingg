package waiying.view

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.stage.Stage
import waiying.model.{Crop, Task, WateringTask, FertilizingTask, PruningTask, HarvestingTask}
import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType

import java.time.LocalDateTime
import java.time.format.{DateTimeFormatter, DateTimeParseException}

class TaskSchedulerEditController {

  @FXML private var dialogTitleLabel: Label = null
  @FXML private var taskTypeComboBox: ComboBox[String] = null
  @FXML private var plantNameComboBox: ComboBox[String] = null
  @FXML private var instructionsArea: TextArea = null
  @FXML private var notesArea: TextArea = null
  @FXML private var scheduledDateField: DatePicker = null
  @FXML private var scheduledTimeComboBox: ComboBox[String] = null
  @FXML private var notificationCheckBox: CheckBox = null
  @FXML private var okButton: Button = null
  @FXML private var cancelButton: Button = null

  private var dialogStage: Stage = _
  private var task: Task = _
  private var isOkClicked = false

  private val taskTypes = ObservableBuffer("Watering", "Fertilizing", "Pruning", "Harvesting")

  private val timeOptions = ObservableBuffer(
    (0 until 24).flatMap(h => Seq("00", "30").map(m => f"$h%02d:$m")): _*
  )

  @FXML
  private def initialize(): Unit = {
    val cropNames = ObservableBuffer(Crop.findAll().map(_.name).distinct.sorted: _*)
    plantNameComboBox.items = cropNames
    if (cropNames.isEmpty) {
      plantNameComboBox.promptText = "No crops found"
      plantNameComboBox.disable = true
    }

    taskTypeComboBox.items = taskTypes
    scheduledTimeComboBox.items = timeOptions
  }

  def setDialogStage(dialogStage: Stage): Unit = {
    this.dialogStage = dialogStage
  }

  def setTask(task: Task): Unit = {
    this.task = task
    dialogTitleLabel.text = if (task.id.isEmpty) "Add New Task" else "Edit Task"
    taskTypeComboBox.value = task.taskType
    plantNameComboBox.value = task.plantName
    instructionsArea.text = task.instructions
    notesArea.text = task.notes
    scheduledDateField.value = task.scheduledDateTime.toLocalDate
    scheduledTimeComboBox.value = task.scheduledDateTime.toLocalTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    notificationCheckBox.selected = task.isNotificationEnabled
  }

  def getIsOkClicked: Boolean = isOkClicked

  @FXML
  private def handleOk(): Unit = {
    if (isInputValid()) {
      val date = scheduledDateField.value.value
      val timeText = scheduledTimeComboBox.value.value
      val time = java.time.LocalTime.parse(timeText, DateTimeFormatter.ofPattern("HH:mm"))
      val scheduledDateTime = LocalDateTime.of(date, time)

      val updatedTask = taskTypeComboBox.value.value match {
        case "Watering" => WateringTask(
          id = task.id,
          plantName = plantNameComboBox.value.value,
          instructions = instructionsArea.text.value,
          notes = notesArea.text.value,
          isCompleted = task.isCompleted,
          scheduledDateTime = scheduledDateTime,
          completedTime = task.completedTime,
          isNotificationEnabled = notificationCheckBox.selected.value
        )
        case "Fertilizing" => FertilizingTask(
          id = task.id,
          plantName = plantNameComboBox.value.value,
          instructions = instructionsArea.text.value,
          notes = notesArea.text.value,
          isCompleted = task.isCompleted,
          scheduledDateTime = scheduledDateTime,
          completedTime = task.completedTime,
          isNotificationEnabled = notificationCheckBox.selected.value
        )
        case "Pruning" => PruningTask(
          id = task.id,
          plantName = plantNameComboBox.value.value,
          instructions = instructionsArea.text.value,
          notes = notesArea.text.value,
          isCompleted = task.isCompleted,
          scheduledDateTime = scheduledDateTime,
          completedTime = task.completedTime,
          isNotificationEnabled = notificationCheckBox.selected.value
        )
        case "Harvesting" => HarvestingTask(
          id = task.id,
          plantName = plantNameComboBox.value.value,
          instructions = instructionsArea.text.value,
          notes = notesArea.text.value,
          isCompleted = task.isCompleted,
          scheduledDateTime = scheduledDateTime,
          completedTime = task.completedTime,
          isNotificationEnabled = notificationCheckBox.selected.value
        )
        case _ => throw new IllegalArgumentException(s"Unknown task type: ${taskTypeComboBox.value.value}")
      }

      updatedTask.save()
      isOkClicked = true
      dialogStage.close()
    }
  }

  @FXML
  private def handleCancel(): Unit = {
    dialogStage.close()
  }

  private def isInputValid(): Boolean = {
    var errorMessage = ""

    if (taskTypeComboBox.value == null || taskTypeComboBox.value.value.trim.isEmpty)
      errorMessage += "No valid task type!\n"
    if (plantNameComboBox.value == null || plantNameComboBox.value.value.trim.isEmpty)
      errorMessage += "No valid plant name!\n"
    if (instructionsArea.text == null || instructionsArea.text.value.trim.isEmpty)
      errorMessage += "No valid instructions!\n"
    if (notesArea.text == null || notesArea.text.value.trim.isEmpty)
      errorMessage += "No valid notes!\n"
    if (scheduledDateField.value == null)
      errorMessage += "No valid date selected!\n"
    if (scheduledTimeComboBox.value == null || scheduledTimeComboBox.value.value.trim.isEmpty)
      errorMessage += "No valid time selected!\n"
    else try {
      java.time.LocalTime.parse(scheduledTimeComboBox.value.value, DateTimeFormatter.ofPattern("HH:mm"))
    } catch {
      case _: DateTimeParseException => errorMessage += "Invalid time format!\n"
    }

    if (errorMessage.nonEmpty) {
      new Alert(AlertType.Error) {
        initOwner(dialogStage)
        title = "Invalid Fields"
        headerText = "Please correct invalid fields"
        contentText = errorMessage
      }.showAndWait()
      false
    } else true
  }
}
