package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, CheckBox, ComboBox, DatePicker, Label, TextArea, TextField, Alert}
import javafx.scene.image.ImageView
import javafx.scene.layout.{VBox, HBox}
import javafx.scene.Node
import javafx.scene.paint.Color
import waiying.model.Task
import waiying.MainApp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import scala.jdk.CollectionConverters._
import scalafx.Includes._
import scalafx.scene.layout.VBox as SFXVBox
import scalafx.scene.control.Alert.AlertType

class TaskSchedulerController {

  // FXML-injected fields must be JavaFX types to work with the FXML loader
  @FXML private var searchBar: TextField = _
  @FXML private var addNewTaskButton: Button = _
  @FXML private var viewCompletedTasksButton: Button = _
  @FXML private var checkboxWatering: CheckBox = _
  @FXML private var checkboxFertilizing: CheckBox = _
  @FXML private var checkboxPruning: CheckBox = _
  @FXML private var checkboxHarvesting: CheckBox = _
  @FXML private var plantTypeComboBox: ComboBox[String] = _
  @FXML private var miniCalendar: DatePicker = _
  @FXML private var taskListVBox: VBox = _
  @FXML private var completedTasksVBox: VBox = _
  @FXML private var plantImageView: ImageView = _
  @FXML private var detailPlantNameLabel: Label = _
  @FXML private var instructionTextArea: TextArea = _
  @FXML private var frequencyLabel: Label = _
  @FXML private var notesTextArea: TextArea = _
  @FXML private var editButton: Button = _
  @FXML private var rescheduleButton: Button = _
  @FXML private var deleteButton: Button = _
  @FXML private var notificationToggle: CheckBox = _

  private var selectedTask: Option[Task] = None
  private var allTasks: List[Task] = List.empty

  /**
   * Initializes the controller. Called automatically after FXML loading.
   */
  @FXML
  def initialize(): Unit = {
    println("TaskSchedulerController initialized successfully!")
    // Make sure we have a database connection and the table exists
    Task.initializeTable()

    // Add event handlers to buttons (since they are not in the FXML)
    addNewTaskButton.onAction = _ => handleNewTask()
    viewCompletedTasksButton.onAction = _ => handleViewCompletedTasks()
    editButton.onAction = _ => handleEditClicked()
    rescheduleButton.onAction = _ => handleRescheduleClicked()
    deleteButton.onAction = _ => handleDeleteClicked()

    loadTasks()
    populatePlantTypeComboBox()
    hookFilterListeners()
    clearTaskDetails()
  }

  /**
   * Loads all tasks from the database and updates the UI.
   */
  private def loadTasks(): Unit = {
    // Refresh the local task list from the database
    allTasks = Task.findAll()

    // Apply filters to tasks
    val filteredTasks = applyFilters(allTasks.filter(!_.isCompleted))
    val completedToday = allTasks.filter(t => t.isCompleted && t.scheduledDateTime.toLocalDate == java.time.LocalDate.now())

    // Clear and repopulate the VBoxes
    taskListVBox.children.clear()
    completedTasksVBox.children.clear()

    filteredTasks.foreach(task => addTaskToVBox(task, taskListVBox))
    completedToday.foreach(task => addTaskToVBox(task, completedTasksVBox))
  }

  /**
   * Creates a UI element for a task and adds it to the specified VBox.
   */
  private def addTaskToVBox(task: Task, container: VBox): Unit = {
    val checkbox = new CheckBox()
    checkbox.selected = task.isCompleted
    checkbox.onAction = _ => {
      task.isCompleted = checkbox.selected.value
      task.save()
      loadTasks()
    }

    val taskTypeLabel = new Label(task.taskType)
    val plantNameLabel = new Label(task.plantName)

    val dueLabel = new Label()
    val formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a")
    val isOverdue = task.scheduledDateTime.isBefore(LocalDateTime.now()) && !task.isCompleted
    dueLabel.setText(if (isOverdue) "Overdue!" else s"Due: ${task.scheduledDateTime.format(formatter)}")

    val taskInfoBox = new VBox(taskTypeLabel, plantNameLabel) { HBox.setHgrow(this, javafx.scene.layout.Priority.ALWAYS) }

    val row = new HBox(checkbox, taskInfoBox, dueLabel)
    row.spacing = 10
    row.alignment = javafx.geometry.Pos.CENTER_LEFT
    row.onMouseClicked = _ => showTaskDetails(task)

    container.children.add(row)
  }

  /**
   * Updates the details pane with information about the selected task.
   */
  private def showTaskDetails(task: Task): Unit = {
    selectedTask = Some(task)
    detailPlantNameLabel.text = s"${task.taskType} for ${task.plantName}"
    instructionTextArea.text = task.instructions
    frequencyLabel.text = "Scheduled: " + task.scheduledDateTime.toLocalDate.toString
    notesTextArea.text = task.notes
    notificationToggle.selected = task.isNotificationEnabled

    editButton.disable = false
    rescheduleButton.disable = false
    deleteButton.disable = false
  }

  /**
   * Clears the details pane.
   */
  private def clearTaskDetails(): Unit = {
    selectedTask = None
    detailPlantNameLabel.text = "Select a task to see details..."
    instructionTextArea.text = ""
    frequencyLabel.text = ""
    notesTextArea.text = ""
    notificationToggle.selected = false

    editButton.disable = true
    rescheduleButton.disable = true
    deleteButton.disable = true
  }

  /**
   * Applies all filters to the list of tasks.
   */
  private def applyFilters(tasks: List[Task]): List[Task] = {
    tasks.filter { task =>
      // Refactored search filter for clarity.
      val searchTerm = searchBar.text.value.trim.toLowerCase
      val searchMatch = searchTerm.isEmpty || task.plantName.toLowerCase.contains(searchTerm)

      val wateringSelected = checkboxWatering.selected.value
      val fertilizingSelected = checkboxFertilizing.selected.value
      val pruningSelected = checkboxPruning.selected.value
      val harvestingSelected = checkboxHarvesting.selected.value

      val noTypeFilter = !wateringSelected && !fertilizingSelected && !pruningSelected && !harvestingSelected
      val typeMatch = noTypeFilter ||
        (wateringSelected && task.taskType == "Watering") ||
        (fertilizingSelected && task.taskType == "Fertilizing") ||
        (pruningSelected && task.taskType == "Pruning") ||
        (harvestingSelected && task.taskType == "Harvesting")

      val plantTypeMatch = plantTypeComboBox.value.value == null || task.plantName == plantTypeComboBox.value.value

      val calendarMatch = miniCalendar.value.value == null || task.scheduledDateTime.toLocalDate.isEqual(miniCalendar.value.value)

      searchMatch && typeMatch && plantTypeMatch && calendarMatch
    }
  }

  /**
   * Populates the plant type combo box with distinct plant names.
   */
  private def populatePlantTypeComboBox(): Unit = {
    // Simulating a crop database with a hardcoded list of plant names
    val cropNames = List(
      "Aloe Vera", "Tomato Plant", "Mint", "Succulent", "Rose", "Orchid",
      "Fiddle Leaf Fig", "Snake Plant", "Basil", "Lavender"
    ).sorted

    plantTypeComboBox.items = scalafx.collections.ObservableBuffer(cropNames: _*)
  }

  /**
   * Hooks up the listeners for all filter components to refresh the task list.
   */
  private def hookFilterListeners(): Unit = {
    val filterAction = (_: Any) => loadTasks()
    searchBar.textProperty().addListener((_, _, _) => loadTasks())
    plantTypeComboBox.valueProperty().addListener((_, _, _) => loadTasks())
    checkboxWatering.selectedProperty().addListener((_, _, _) => loadTasks())
    checkboxFertilizing.selectedProperty().addListener((_, _, _) => loadTasks())
    checkboxPruning.selectedProperty().addListener((_, _, _) => loadTasks())
    checkboxHarvesting.selectedProperty().addListener((_, _, _) => loadTasks())
    miniCalendar.valueProperty().addListener((_, _, _) => loadTasks())
  }

  // Handlers for buttons

  @FXML def handleNewTask(): Unit = {
    // Corrected constructor call with all required parameters
    val newTask = new Task(
      id = "",
      taskType = "New Task",
      plantName = "New Plant",
      instructions = "",
      notes = "",
      isCompleted = false,
      scheduledDateTime = LocalDateTime.now(),
      isNotificationEnabled = false
    )
    if (MainApp.showTaskEditDialog(Some(newTask))) {
      MainApp.refreshTaskData()
      loadTasks()
      println("New task added.")
    }
  }

  @FXML def handleViewCompletedTasks(): Unit = {
    // This button could be used to toggle visibility or navigate to a dedicated view.
    // For now, let's just log it.
    println("Viewing completed tasks...")
    showAlert("Feature Not Implemented", "This button is a placeholder. You can implement logic here to show a different view or filter tasks.")
  }

  @FXML def handleEditClicked(): Unit = {
    selectedTask match {
      case Some(task) =>
        if (MainApp.showTaskEditDialog(Some(task))) {
          MainApp.refreshTaskData()
          loadTasks()
          clearTaskDetails()
          println(s"Task ${task.id} updated.")
        }
      case None =>
        showAlert("No task selected", "Please select a task to edit.")
    }
  }

  @FXML def handleRescheduleClicked(): Unit = {
    selectedTask match {
      case Some(task) =>
        // Example: Reschedule to tomorrow
        task.scheduledDateTime = LocalDateTime.now().plusDays(1)
        task.save()
        loadTasks()
        clearTaskDetails()
        showAlert("Task Rescheduled", s"${task.taskType} for ${task.plantName} has been rescheduled to tomorrow.")
      case None =>
        showAlert("No task selected", "Please select a task to reschedule.")
    }
  }

  @FXML def handleDeleteClicked(): Unit = {
    selectedTask match {
      case Some(task) =>
        task.delete()
        MainApp.refreshTaskData()
        loadTasks()
        clearTaskDetails()
        showAlert("Task Deleted", s"${task.taskType} for ${task.plantName} has been deleted.")
      case None =>
        showAlert("No task selected", "Please select a task to delete.")
    }
  }

  /**
   * Helper function to show a standard alert dialog.
   */
  private def showAlert(title: String, content: String): Unit = {
    val alert = new scalafx.scene.control.Alert(AlertType.Information)
    alert.initOwner(MainApp.stage)
    alert.title = title
    // Fixed ambiguous overload by using a Scala Option for an empty value
    alert.headerText = None
    alert.contentText = content
    alert.showAndWait()
  }
}
