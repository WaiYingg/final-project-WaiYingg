package waiying.view

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.stage.Stage
import waiying.model.{Crop, Task}
import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType

import java.time.LocalDateTime
import java.time.format.{DateTimeFormatter, DateTimeParseException}

class TaskSchedulerEditController {

  @FXML private var dialogTitleLabel: Label = _
  @FXML private var taskTypeComboBox: ComboBox[String] = _
  @FXML private var plantNameComboBox: ComboBox[String] = _
  @FXML private var instructionsArea: TextArea = _
  @FXML private var notesArea: TextArea = _
  @FXML private var scheduledDateField: DatePicker = _
  @FXML private var scheduledTimeComboBox: ComboBox[String] = _
  @FXML private var notificationCheckBox: CheckBox = _
  @FXML private var okButton: Button = _
  @FXML private var cancelButton: Button = _

  private var dialogStage: Stage = _
  private var task: Task = _
  private var isOkClicked = false

  private val taskTypes = ObservableBuffer("Watering", "Fertilizing", "Pruning", "Harvesting")

  private val timeOptions = ObservableBuffer(
    (0 until 24).flatMap(h => Seq("00", "30").map(m => f"$h%02d:$m")): _*
  )

  @FXML
  private def initialize(): Unit = {
    // Dynamically load crop names from the database
    val cropNames = ObservableBuffer(Crop.findAllNames(): _*)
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

  def setTask(taskOpt: Option[Task]): Unit = {
    task = taskOpt.getOrElse(new Task(
      taskType = "", plantName = "", instructions = "", notes = ""
    ))

    dialogTitleLabel.text = if (taskOpt.isEmpty) "Add New Task" else "Edit Task"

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
      task.taskType = taskTypeComboBox.value.value
      task.plantName = plantNameComboBox.value.value
      task.instructions = instructionsArea.text.value
      task.notes = notesArea.text.value
      task.isNotificationEnabled = notificationCheckBox.selected.value

      val date = scheduledDateField.value.value
      val timeText = scheduledTimeComboBox.value.value
      val time = java.time.LocalTime.parse(timeText, DateTimeFormatter.ofPattern("HH:mm"))
      task.scheduledDateTime = LocalDateTime.of(date, time)

      task.save()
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

    if (taskTypeComboBox.value == null || taskTypeComboBox.value.value.isEmpty)
      errorMessage += "No valid task type!\n"
    if (plantNameComboBox.value == null || plantNameComboBox.value.value.isEmpty)
      errorMessage += "No valid plant name!\n"
    if (scheduledDateField.value == null)
      errorMessage += "No valid date selected!\n"
    if (scheduledTimeComboBox.value == null || scheduledTimeComboBox.value.value.isEmpty)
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
