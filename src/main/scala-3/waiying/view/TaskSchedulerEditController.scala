package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, CheckBox, ComboBox, DatePicker, Label, TextArea, TextField}
import javafx.stage.Stage
import waiying.model.Task
import scalafx.Includes._
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import scalafx.collections.ObservableBuffer

/**
 * Controller for the Task Add/Edit dialog.
 * This controller can handle both adding a new task and editing an existing one.
 */
class TaskSchedulerEditController {

  // FXML elements, injected by the FXMLLoader
  @FXML
  private var dialogTitleLabel: Label = _
  @FXML
  private var taskTypeField: TextField = _
  @FXML
  private var plantNameComboBox: ComboBox[String] = _
  @FXML
  private var instructionsArea: TextArea = _
  @FXML
  private var notesArea: TextArea = _
  @FXML
  private var scheduledDateField: DatePicker = _
  @FXML
  private var scheduledTimeField: TextField = _
  @FXML
  private var notificationCheckBox: CheckBox = _
  @FXML
  private var okButton: Button = _
  @FXML
  private var cancelButton: Button = _

  // State variables for the controller
  private var dialogStage: Stage = _
  private var task: Task = _
  private var isOkClicked = false

  // A hardcoded list of sample plants for the searchable ComboBox
  private val plantList = ObservableBuffer(
    "Aloe Vera", "Tomato Plant", "Mint", "Succulent", "Rose", "Orchid",
    "Fiddle Leaf Fig", "Snake Plant", "Basil", "Lavender"
  )

  /**
   * Initializes the controller class. This method is automatically called
   * after the fxml file has been loaded.
   */
  @FXML
  private def initialize(): Unit = {
    // Populate the ComboBox with the list of plants
    plantNameComboBox.items = plantList
  }

  /**
   * Sets the stage for this dialog.
   * @param dialogStage The dialog stage.
   */
  def setDialogStage(dialogStage: Stage): Unit = {
    this.dialogStage = dialogStage
  }

  /**
   * Sets the task to be edited in the dialog. If a task is not provided (None),
   * a new, empty task is created for the "Add" functionality.
   * @param taskOpt The optional Task instance.
   */
  def setTask(taskOpt: Option[Task]): Unit = {
    task = taskOpt.getOrElse(new Task(
      taskType = "",
      plantName = "",
      instructions = "",
      notes = ""
    ))

    // --- THIS IS THE DYNAMIC TITLE LOGIC ---
    if (taskOpt.isEmpty) {
      dialogTitleLabel.text = "Add New Task"
    } else {
      dialogTitleLabel.text = "Edit Task"
    }
    // --- END OF DYNAMIC TITLE LOGIC ---

    taskTypeField.text = task.taskType
    plantNameComboBox.value = task.plantName
    instructionsArea.text = task.instructions
    notesArea.text = task.notes
    scheduledDateField.value = task.scheduledDateTime.toLocalDate
    scheduledTimeField.text = task.scheduledDateTime.toLocalTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    notificationCheckBox.selected = task.isNotificationEnabled
  }

  /**
   * Returns true if the user clicked OK, false otherwise.
   */
  def getIsOkClicked: Boolean = isOkClicked

  /**
   * Handles the OK button click. Validates input, updates the task object,
   * saves it to the database, and closes the dialog.
   */
  @FXML
  private def handleOk(): Unit = {
    if (isInputValid()) {
      // Update the task object with new data from the UI
      task.taskType = taskTypeField.text.value
      task.plantName = plantNameComboBox.value.value
      task.instructions = instructionsArea.text.value
      task.notes = notesArea.text.value
      task.isNotificationEnabled = notificationCheckBox.selected.value

      // Combine date and time
      val date = scheduledDateField.value.value
      val timeText = scheduledTimeField.text.value
      try {
        val time = java.time.LocalTime.parse(timeText, DateTimeFormatter.ofPattern("HH:mm"))
        task.scheduledDateTime = LocalDateTime.of(date, time)
      } catch {
        case _: DateTimeParseException =>
        // This should be handled by isInputValid, but serves as a safeguard.
      }

      // Save the updated/new task to the database
      task.save()

      isOkClicked = true
      dialogStage.close()
    }
  }

  /**
   * Handles the Cancel button click by simply closing the dialog.
   */
  @FXML
  private def handleCancel(): Unit = {
    dialogStage.close()
  }

  /**
   * Validates the user input in the form to ensure required fields are not empty
   * and the time format is correct.
   * @return true if the input is valid, otherwise false.
   */
  private def isInputValid(): Boolean = {
    var errorMessage = ""

    if (taskTypeField.text.value == null || taskTypeField.text.value.length == 0) {
      errorMessage += "No valid task type!\n"
    }
    if (plantNameComboBox.value.value == null || plantNameComboBox.value.value.length == 0) {
      errorMessage += "No valid plant name!\n"
    }
    if (scheduledDateField.value.value == null) {
      errorMessage += "No valid date selected!\n"
    }

    // Check if time is in a valid HH:mm format
    try {
      java.time.LocalTime.parse(scheduledTimeField.text.value, DateTimeFormatter.ofPattern("HH:mm"))
    } catch {
      case _: DateTimeParseException =>
        errorMessage += "Invalid time format (use HH:mm)!\n"
    }

    if (errorMessage.length == 0) {
      true
    } else {
      new Alert(AlertType.Error) {
        initOwner(dialogStage)
        title = "Invalid Fields"
        headerText = "Please correct invalid fields"
        contentText = errorMessage
      }.showAndWait()
      false
    }
  }
}
