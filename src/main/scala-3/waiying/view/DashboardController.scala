package waiying.view

import javafx.fxml.{FXML, FXMLLoader, Initializable}
import javafx.scene.control.{CheckBox, Label}
import javafx.scene.input.MouseEvent
import java.net.URL
import java.util.ResourceBundle
import scalafx.application.Platform
import scalafx.stage.Stage
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future
import scalafx.Includes._ // Keep this for implicit conversions where needed

class DashboardController extends Initializable {

  // Explicitly declare FXML injected fields as JavaFX types and use @FXML
  @FXML private var dateTimeLabel: javafx.scene.control.Label = _
  @FXML private var logoutLabel: javafx.scene.control.Label = _
  @FXML private var waterTomatoCheckBox: javafx.scene.control.CheckBox = _
  @FXML private var waterSpinachCheckBox: javafx.scene.control.CheckBox = _

  // The root pane reference, useful for getting the stage
  // If your AnchorPane in FXML had fx:id="rootPane", you would annotate it:
  // @FXML private var rootPane: javafx.scene.layout.AnchorPane = _

  /**
   * Initializes the controller class. This method is automatically called
   * after the FXML file has been loaded.
   */
  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    // When accessing these, you can either use their JavaFX methods directly (e.g., .setText())
    // or rely on scalafx.Includes._ for implicit conversions to ScalaFX types (e.g., .text =).
    // The latter is generally preferred for idiomatic ScalaFX.

    updateDateTime()
    startDateTimeUpdater()
  }

  /**
   * Updates the dateTimeLabel with the current date and time.
   */
  private def updateDateTime(): Unit = {
    val now = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy HH:mm:ss")
    Platform.runLater {
      if (dateTimeLabel != null) {
        dateTimeLabel.setText(now.format(formatter)) // Using setText for JavaFX Label
      }
    }
  }

  /**
   * Starts a background thread to update the date and time label every second.
   */
  private def startDateTimeUpdater(): Unit = {
    Future {
      while (true) {
        updateDateTime()
        Thread.sleep(1000) // Update every second
      }
    }
  }

  /**
   * Handles the logout click event.
   */
  @FXML // It's good practice to annotate event handlers with @FXML
  def handleLogoutClick(event: MouseEvent): Unit = {
    println("Logout clicked!")
    val sourceNode = event.getSource.asInstanceOf[javafx.scene.Node]
    val currentStage = sourceNode.getScene.getWindow.asInstanceOf[Stage] // Cast to ScalaFX Stage
    currentStage.close()
    // In a real application, you might want to navigate back to the login screen
    // For example, if you had a reference to MainApp:
    // MainApp.showLogin()
  }

  /**
   * Handles the reminder checkbox checked event.
   */
  @FXML
  def handleReminderChecked(event: javafx.event.ActionEvent): Unit = { // Use JavaFX ActionEvent
    val source = event.getSource.asInstanceOf[javafx.scene.control.CheckBox]
    println(s"Reminder '${source.getText}' checked: ${source.isSelected}") // Use getText and isSelected
    // Implement logic for when a reminder is checked/unchecked
  }

  /**
   * Handles the Crop Management module click.
   */
  @FXML
  def handleCropManagementClick(event: MouseEvent): Unit = {
    println("Crop Management clicked!")
    // Navigation logic would go here, likely calling a method on MainApp
    // Example: MainApp.showCropManagement()
  }

  @FXML def handleGardenLayoutClick(event: MouseEvent): Unit = { println("Garden Layout clicked!") }
  @FXML def handleTaskSchedulerClick(event: MouseEvent): Unit = { println("Task Scheduler clicked!") }
  @FXML def handleHealthDiaryClick(event: MouseEvent): Unit = { println("Health Diary clicked!") }
  @FXML def handleInventoryClick(event: MouseEvent): Unit = { println("Inventory Management clicked!") }
  @FXML def handleUserManagementClick(event: MouseEvent): Unit = { println("User Management clicked!") }
}
