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

import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import waiying.model.Task // Your Task model (make sure this import matches your project structure)

class DashboardController extends Initializable {

  @FXML private var dateTimeLabel: Label = _
  @FXML private var logoutLabel: Label = _

  // Container VBox to dynamically add reminder checkboxes
  @FXML private var reminderVBox: VBox = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    updateDateTime()
    startDateTimeUpdater()
    loadDynamicTaskReminders()  // Load dynamic checkboxes on initialize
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

  // New method to load reminders dynamically from tasks
  private def loadDynamicTaskReminders(): Unit = {
    if (reminderVBox == null) {
      println("reminderVBox is not injected. Make sure your FXML has a VBox with fx:id='reminderVBox'.")
      return
    }

    reminderVBox.getChildren.clear()

    val titleLabel = new Label("Daily Reminders")
    titleLabel.getStyleClass.add("reminderTitle")
    reminderVBox.getChildren.add(titleLabel)

    try {
      val tasks = Task.findAll().filterNot(_.isCompleted)

      tasks.foreach { task =>
        val cb = new CheckBox(s"${task.taskType} for ${task.plantName}")
        cb.setSelected(false)

        cb.setOnAction { _ =>
          if (cb.isSelected) {
            // Show confirmation dialog
            val alert = new scalafx.scene.control.Alert(scalafx.scene.control.Alert.AlertType.Confirmation) {
              initOwner(MainApp.stage)
              title = "Confirm Completion"
              headerText = "Mark Task as Completed"
              contentText = s"Is the task '${task.taskType} for ${task.plantName}' completed?"
            }
            val result = alert.showAndWait()

            result match {
              case Some(scalafx.scene.control.ButtonType.OK) =>
                // Mark task completed and save
                task.isCompleted = true
                task.completedTime = Some(java.time.LocalDateTime.now())
                task.save()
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
