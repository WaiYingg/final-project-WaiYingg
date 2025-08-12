package waiying.view

import javafx.fxml.{FXML, Initializable}
import javafx.scene.control.{CheckBox, Label}
import javafx.scene.input.MouseEvent
import javafx.scene.layout.VBox

import java.net.URL
import java.util.ResourceBundle
import scalafx.application.Platform
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import waiying.MainApp // Import MainApp object
import waiying.model.{Task, WateringTask, FertilizingTask, PruningTask, HarvestingTask}

import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DashboardController extends Initializable {

  @FXML private var dateTimeLabel: Label = _
  @FXML private var logoutLabel: Label = _

  // Container VBox to dynamically add reminder checkboxes
  @FXML private var reminderVBox: VBox = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    updateDateTime()
    startDateTimeUpdater()
    loadDynamicTaskReminders()
  }

  private def updateDateTime(): Unit = {
    val now = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy HH:mm:ss")
    Platform.runLater {
      if (dateTimeLabel != null) {
        dateTimeLabel.setText(now.format(formatter))
      }
    }
  }

  private def startDateTimeUpdater(): Unit = {
    Future {
      while (true) {
        updateDateTime()
        Thread.sleep(1000)
      }
    }
  }

  private def loadDynamicTaskReminders(): Unit = {
    if (reminderVBox == null) {
      println("reminderVBox is not injected. Make sure your FXML has a VBox with fx:id='reminderVBox'.")
      return
    }

    reminderVBox.getChildren.clear()

    val titleLabel = new Label("Daily Reminders")
    titleLabel.getStyleClass.add("reminder-title")
    reminderVBox.getChildren.add(titleLabel)

    try {
      val tasks = Task.findAll().filterNot(_.isCompleted)

      tasks.foreach { task =>
        val cb = new CheckBox(s"${task.taskType} for ${task.plantName}")
        cb.setSelected(false)

        cb.setOnAction { _ =>
          if (cb.isSelected) {
            val alert = new scalafx.scene.control.Alert(scalafx.scene.control.Alert.AlertType.Confirmation) {
              initOwner(MainApp.stage)
              title = "Confirm Completion"
              headerText = "Mark Task as Completed"
              contentText = s"Is the task '${task.taskType} for ${task.plantName}' completed?"
            }
            val result = alert.showAndWait()

            result match {
              case Some(scalafx.scene.control.ButtonType.OK) =>
                val updatedTask = task.taskType match {
                  case "Watering" => task.asInstanceOf[WateringTask].copy(isCompleted = true, completedTime = Some(java.time.LocalDateTime.now()))
                  case "Fertilizing" => task.asInstanceOf[FertilizingTask].copy(isCompleted = true, completedTime = Some(java.time.LocalDateTime.now()))
                  case "Pruning" => task.asInstanceOf[PruningTask].copy(isCompleted = true, completedTime = Some(java.time.LocalDateTime.now()))
                  case "Harvesting" => task.asInstanceOf[HarvestingTask].copy(isCompleted = true, completedTime = Some(java.time.LocalDateTime.now()))
                  case _ => task
                }
                updatedTask.save()
                println(s"Task '${task.taskType} for ${task.plantName}' marked as completed.")
                // Reload reminders to update UI
                loadDynamicTaskReminders()

              case _ =>
                // User cancelled, uncheck box
                cb.setSelected(false)
            }
          }
        }
        reminderVBox.getChildren.add(cb)
      }
    } catch {
      case ex: Exception =>
        println(s"Error loading tasks for reminders: ${ex.getMessage}")
    }
  }

  @FXML
  def handleLogoutClick(event: MouseEvent): Unit = {
    println("Logout clicked!")

    val alert = new Alert(AlertType.Information) {
      initOwner(MainApp.stage)
      title = "Logout"
      headerText = None
      contentText = "Logout successfully. Thank you for using this Ying's Urban Faming Mangement System."
    }

    alert.showAndWait().foreach { _ =>
      MainApp.showLogin()
    }
  }

  @FXML
  def handleCropManagementClick(event: MouseEvent): Unit = {
    println("Crop Management clicked! Requesting navigation to Crop Management page via MainApp.")
    MainApp.showCropManagement()
  }

  @FXML
  def handleGardenLayoutClick(event: MouseEvent): Unit = {
    println("Garden Layout clicked!")
    MainApp.showGardenLayout()
  }

  @FXML
  def handleTaskSchedulerClick(event: MouseEvent): Unit = {
    println("Task Scheduler clicked!")
    MainApp.showTaskScheduler()
  }

  @FXML
  def handleHealthDiaryClick(event: MouseEvent): Unit = {
    println("Health Diary clicked!")
    MainApp.showHealthDiary()
  }

  @FXML
  def handleInventoryClick(event: MouseEvent): Unit = {
    println("Inventory Management clicked!")
    MainApp.showInventoryManagement()
  }

  @FXML
  def handleProfileClick(event: MouseEvent): Unit = {
    println("Profile clicked!")
    MainApp.showProfile()
  }
}
