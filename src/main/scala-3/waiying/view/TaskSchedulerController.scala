package waiying.view

import javafx.fxml.FXML
import javafx.scene.control._
import javafx.scene.image.ImageView
import javafx.scene.layout.{VBox, HBox}
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import scala.jdk.CollectionConverters._
import scalafx.Includes._
import scalafx.scene.control.Alert.AlertType
import javafx.scene.image.Image

import waiying.model.{Task, WateringTask, FertilizingTask, PruningTask, HarvestingTask, Crop}
import waiying.MainApp
import java.io.File

class TaskSchedulerController {

  @FXML private var searchBar: TextField = null
  @FXML private var addNewTaskButton: Button = null
  @FXML private var checkboxWatering: CheckBox = null
  @FXML private var checkboxFertilizing: CheckBox = null
  @FXML private var checkboxPruning: CheckBox = null
  @FXML private var checkboxHarvesting: CheckBox = null
  @FXML private var plantTypeComboBox: ComboBox[String] = null
  @FXML private var taskListVBox: VBox = null
  @FXML private var taskScrollPane: ScrollPane = null
  @FXML private var completedTasksVBox: VBox = null
  @FXML private var plantImageView: ImageView = null
  @FXML private var detailPlantNameLabel: Label = null
  @FXML private var instructionTextArea: TextArea = _
  @FXML private var frequencyLabel: Label = null
  @FXML private var notesTextArea: TextArea = null
  @FXML private var editButton: Button = null
  @FXML private var rescheduleButton: Button = null
  @FXML private var deleteButton: Button = null
  @FXML private var notificationToggle: CheckBox = null

  private var selectedTask: Option[Task] = None
  private var allTasks: List[Task] = List.empty

  @FXML
  def initialize(): Unit = {
    println("TaskSchedulerController initialized successfully!")
    Task.initializeTable()

    taskListVBox.getChildren.removeIf(_.isInstanceOf[HBox])
    completedTasksVBox.getChildren.removeIf(_.isInstanceOf[HBox])

    addNewTaskButton.setOnAction(_ => handleNewTask())
    editButton.setOnAction(_ => handleEditClicked())
    rescheduleButton.setOnAction(_ => handleRescheduleClicked())
    deleteButton.setOnAction(_ => handleDeleteClicked())

    loadTasks()
    populatePlantTypeComboBox()
    hookFilterListeners()
    clearTaskDetails()
  }

  private def loadTasks(): Unit = {
    allTasks = Task.findAll()

    val filteredTasks = applyFilters(allTasks.filter(!_.isCompleted))
    val completedTasks = allTasks.filter(_.isCompleted)

    taskListVBox.getChildren.clear()
    completedTasksVBox.getChildren.clear()

    filteredTasks.foreach(task => addTaskToVBox(task, taskListVBox))
    completedTasks.foreach(task => addTaskToVBox(task, completedTasksVBox))

    taskScrollPane.setVvalue(1.0)
  }

  private def addTaskToVBox(task: Task, container: VBox): Unit = {
    val card = new VBox()
    card.setSpacing(6)
    card.getStyleClass.add("taskSchedulerTaskCard")
    VBox.setMargin(card, new javafx.geometry.Insets(6, 16, 6, 30))

    val taskTypeLabel = new Label(s"🛠 ${task.taskType}")
    taskTypeLabel.getStyleClass.add("taskSchedulerTaskTitle")

    val plantLabel = new Label(s"🌱 ${task.plantName}")
    plantLabel.getStyleClass.add("taskSchedulerTaskSub")

    val dueLabel = new Label()
    val formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a")

    if (task.isCompleted) {
      task.completedTime.foreach { time =>
        dueLabel.setText(s"✔ Completed: ${time.format(formatter)}")
        dueLabel.getStyleClass.add("taskSchedulerTaskComplete")
      }
    } else {
      val isOverdue = task.scheduledDateTime.isBefore(LocalDateTime.now())
      dueLabel.setText(
        if (isOverdue) "⚠ Overdue!" else s"📅 Due: ${task.scheduledDateTime.format(formatter)}"
      )
      dueLabel.getStyleClass.add(
        if (isOverdue) "taskSchedulerTaskOverdue" else "taskSchedulerTaskDue"
      )
    }

    val checkbox = new CheckBox("Mark as Done")
    checkbox.setSelected(task.isCompleted)
    checkbox.setOnAction(_ => {
      // Logic has been updated to handle immutable objects
      if (checkbox.isSelected) {
        if (!task.isCompleted) {
          val alert = new scalafx.scene.control.Alert(AlertType.Confirmation)
          alert.initOwner(MainApp.stage)
          alert.title = "Mark as Completed"
          alert.headerText = "Complete this task?"
          alert.contentText = s"${task.taskType} for ${task.plantName}"

          val result = alert.showAndWait()
          result match {
            case Some(scalafx.scene.control.ButtonType.OK) =>
              val updatedTask = task.taskType match {
                case "Watering" => task.asInstanceOf[WateringTask].copy(isCompleted = true, completedTime = Some(LocalDateTime.now()))
                case "Fertilizing" => task.asInstanceOf[FertilizingTask].copy(isCompleted = true, completedTime = Some(LocalDateTime.now()))
                case "Pruning" => task.asInstanceOf[PruningTask].copy(isCompleted = true, completedTime = Some(LocalDateTime.now()))
                case "Harvesting" => task.asInstanceOf[HarvestingTask].copy(isCompleted = true, completedTime = Some(LocalDateTime.now()))
                case _ => task
              }
              updatedTask.save()
              loadTasks()
              clearTaskDetails()
            case _ =>
              checkbox.setSelected(false)
          }
        }
      } else {
        if (task.isCompleted) {
          val alert = new scalafx.scene.control.Alert(AlertType.Confirmation)
          alert.initOwner(MainApp.stage)
          alert.title = "Mark as Incomplete"
          alert.headerText = "Undo completion?"
          alert.contentText = s"Mark ${task.taskType} for ${task.plantName} as not completed?"

          val result = alert.showAndWait()
          result match {
            case Some(scalafx.scene.control.ButtonType.OK) =>
              val updatedTask = task.taskType match {
                case "Watering" => task.asInstanceOf[WateringTask].copy(isCompleted = false, completedTime = None)
                case "Fertilizing" => task.asInstanceOf[FertilizingTask].copy(isCompleted = false, completedTime = None)
                case "Pruning" => task.asInstanceOf[PruningTask].copy(isCompleted = false, completedTime = None)
                case "Harvesting" => task.asInstanceOf[HarvestingTask].copy(isCompleted = false, completedTime = None)
                case _ => task
              }
              updatedTask.save()
              loadTasks()
              clearTaskDetails()
            case _ =>
              checkbox.setSelected(true)
          }
        }
      }
    })

    card.getChildren.addAll(taskTypeLabel, plantLabel, dueLabel, checkbox)
    card.setOnMouseClicked(_ => showTaskDetails(task))
    container.getChildren.add(card)
  }

  private def showTaskDetails(task: Task): Unit = {
    selectedTask = Some(task)
    detailPlantNameLabel.setText(s"${task.taskType} for ${task.plantName}")
    instructionTextArea.setText(task.instructions)

    val cropOpt = Crop.findAll().find(_.name.equalsIgnoreCase(task.plantName))
    cropOpt match {
      case Some(crop) =>
        crop.imagePath match {
          case Some(path) if path.nonEmpty =>
            try {
              val file = new File(path)
              val image = new Image(file.toURI.toString, 150, 120, true, true)
              plantImageView.setImage(image)
            } catch {
              case e: Exception =>
                println(s"Error loading image from '$path': ${e.getMessage}")
                plantImageView.setImage(null)
            }
          case _ => plantImageView.setImage(null)
        }
      case None =>
        plantImageView.setImage(null)
    }

    task.completedTime match {
      case Some(time) =>
        val formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a")
        frequencyLabel.setText(s"Completed: ${time.format(formatter)}")
      case None =>
        frequencyLabel.setText("Scheduled: " + task.scheduledDateTime.toLocalDate.toString)
    }

    notesTextArea.setText(task.notes)

    editButton.setDisable(false)
    rescheduleButton.setDisable(false)
    deleteButton.setDisable(false)
  }

  private def clearTaskDetails(): Unit = {
    selectedTask = None
    detailPlantNameLabel.setText("Select a task to see details...")
    instructionTextArea.setText("")
    frequencyLabel.setText("")
    notesTextArea.setText("")
    notificationToggle.setSelected(false)

    editButton.setDisable(true)
    rescheduleButton.setDisable(true)
    deleteButton.setDisable(true)
  }

  private def applyFilters(tasks: List[Task]): List[Task] = {
    tasks.filter { task =>
      val searchTerm = searchBar.getText.trim.toLowerCase
      val searchMatch = searchTerm.isEmpty || task.plantName.toLowerCase.contains(searchTerm)

      val wateringSelected = checkboxWatering.isSelected
      val fertilizingSelected = checkboxFertilizing.isSelected
      val pruningSelected = checkboxPruning.isSelected
      val harvestingSelected = checkboxHarvesting.isSelected

      val noTypeFilter = !wateringSelected && !fertilizingSelected && !pruningSelected && !harvestingSelected
      val typeMatch = noTypeFilter ||
        (wateringSelected && task.isInstanceOf[WateringTask]) ||
        (fertilizingSelected && task.isInstanceOf[FertilizingTask]) ||
        (pruningSelected && task.isInstanceOf[PruningTask]) ||
        (harvestingSelected && task.isInstanceOf[HarvestingTask])

      val selectedPlantType = plantTypeComboBox.getValue
      val plantTypeMatch = selectedPlantType == null || task.plantName == selectedPlantType

      searchMatch && typeMatch && plantTypeMatch
    }
  }

  private def populatePlantTypeComboBox(): Unit = {
    try {
      val cropNames = Crop.findAll().map(_.name).distinct.sorted
      plantTypeComboBox.setItems(scalafx.collections.ObservableBuffer(cropNames: _*))
    } catch {
      case ex: Exception =>
        println(s"Error loading crop names: ${ex.getMessage}")
        showAlert("Database Error", "Unable to load crop names from the database.")
    }
  }

  private def hookFilterListeners(): Unit = {
    searchBar.textProperty().addListener((_, _, _) => loadTasks())
    plantTypeComboBox.valueProperty().addListener((_, _, _) => loadTasks())
    checkboxWatering.selectedProperty().addListener((_, _, _) => loadTasks())
    checkboxFertilizing.selectedProperty().addListener((_, _, _) => loadTasks())
    checkboxPruning.selectedProperty().addListener((_, _, _) => loadTasks())
    checkboxHarvesting.selectedProperty().addListener((_, _, _) => loadTasks())
  }

  @FXML def handleNewTask(): Unit = {
    val defaultTask = WateringTask(
      plantName = "New Plant",
      instructions = "",
      notes = "",
      isNotificationEnabled = false
    )

    if (MainApp.showTaskEditDialog(Some(defaultTask))) {
      MainApp.refreshTaskData()
      loadTasks()
      println("New task added.")
    }
  }

  @FXML def handleViewCompletedTasks(): Unit = {
    showAlert("Feature Not Implemented", "This button is a placeholder. You can implement logic here to show a different view or filter tasks.")
  }

  @FXML def handleEditClicked(): Unit = {
    selectedTask match {
      case Some(task) =>
        if (MainApp.showTaskEditDialog(Some(task))) {
          MainApp.refreshTaskData()
          loadTasks()
          clearTaskDetails()
        }
      case None =>
        showAlert("No task selected", "Please select a task to edit.")
    }
  }

  @FXML def handleRescheduleClicked(): Unit = {
    selectedTask match {
      case Some(task) =>
        val updatedTask = task.taskType match {
          case "Watering" => task.asInstanceOf[WateringTask].copy(scheduledDateTime = LocalDateTime.now().plusDays(1))
          case "Fertilizing" => task.asInstanceOf[FertilizingTask].copy(scheduledDateTime = LocalDateTime.now().plusDays(1))
          case "Pruning" => task.asInstanceOf[PruningTask].copy(scheduledDateTime = LocalDateTime.now().plusDays(1))
          case "Harvesting" => task.asInstanceOf[HarvestingTask].copy(scheduledDateTime = LocalDateTime.now().plusDays(1))
          case _ => task
        }
        updatedTask.save()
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

  private def showAlert(title: String, content: String): Unit = {
    val alert = new scalafx.scene.control.Alert(AlertType.Information)
    alert.initOwner(MainApp.stage)
    alert.title = title
    alert.headerText = None
    alert.contentText = content
    alert.showAndWait()
  }

  def deleteTasksByCropName(cropName: String): Unit = {
    val tasksToDelete = Task.findAll().filter(_.plantName.equalsIgnoreCase(cropName))
    tasksToDelete.foreach { task =>
      try {
        task.delete()
      } catch {
        case ex: Exception =>
          println(s"Failed to delete task '${task.taskType}' for crop '$cropName': ${ex.getMessage}")
      }
    }
    MainApp.refreshTaskData()
    loadTasks()
    clearTaskDetails()
    println(s"Deleted ${tasksToDelete.size} tasks for crop '$cropName'.")
  }
}
