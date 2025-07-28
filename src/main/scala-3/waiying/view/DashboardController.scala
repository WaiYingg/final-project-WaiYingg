package waiying.view // Your specified package

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.control.CheckBox
import javafx.scene.control.Label
import javafx.scene.input.MouseEvent
import javafx.event.ActionEvent
import javafx.stage.Stage
import scalafx.Includes.* // Import ScalaFX implicits for easier JavaFX to ScalaFX conversions
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import java.util.Locale

class DashboardController {

  // FXML injected elements
  @FXML
  private var dateTimeLabel: Label = _

  @FXML
  private var logoutLabel: Label = _

  @FXML
  private var waterTomatoCheckBox: CheckBox = _

  @FXML
  private var waterSpinachCheckBox: CheckBox = _

  // This method is called automatically after the FXML file has been loaded.
  @FXML
  def initialize(): Unit = {
    println("DashboardController initialized.")
    updateDateTime()
    // You can add more initialization logic here, e.g., load reminders from a file/DB
  }

  // Method to update the date and time label
  private def updateDateTime(): Unit = {
    // Current time is Sunday, July 27, 2025 at 10:59:09 PM +08.
    // Location is Shah Alam, Selangor, Malaysia.
    val now = LocalDateTime.now(ZoneId.of("Asia/Kuala_Lumpur"))
    val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy, hh:mm a", Locale.ENGLISH)
    dateTimeLabel.setText(now.format(formatter))
  }

  // --- Event Handlers for UI Elements ---

  @FXML
  private def handleLogoutClick(event: MouseEvent): Unit = {
    println("Logout clicked! Attempting to return to Login page.")
    try {
      // Load the Login FXML
      val resource = getClass.getResource("/waiying/view/Login.fxml") // Assuming Login.fxml is in the same package
      if (resource == null) {
        throw new Exception("Login.fxml not found! Ensure it's in src/main/resources/waiying/view/")
      }
      val loader = new FXMLLoader(resource)
      val loginRoot: Parent = loader.load()

      // Get the current stage from the event source
      val currentStage: Stage = logoutLabel.getScene.getWindow.asInstanceOf[Stage]
      currentStage.setScene(new Scene(loginRoot))
      currentStage.setTitle("Urban Farming System - Login") // Set login page title
      currentStage.show()

      println("Successfully navigated to Login page.")
    } catch {
      case e: IOException =>
        e.printStackTrace()
        System.err.println(s"Error loading Login page: ${e.getMessage}")
        new Alert(AlertType.Error) {
          initOwner(logoutLabel.getScene.getWindow.asInstanceOf[Stage]) // Use ScalaFX stage conversion
          title = "Navigation Error"
          headerText = "Could not open Login page"
          contentText = s"An error occurred: ${e.getMessage}. Please check the FXML path."
        }.showAndWait()
    }
  }

  @FXML
  private def handleReminderChecked(event: ActionEvent): Unit = {
    val source = event.getSource.asInstanceOf[CheckBox]
    println(s"Reminder: ${source.getText} checked: ${source.isSelected}")
    // Here you would typically save the state of the reminder (e.g., to a database or preferences)
  }

  // --- Event Handlers for Grid Tiles ---
  // Each of these will load a new scene (you'll need to create these FXML files)

  @FXML
  private def handleCropManagementClick(event: MouseEvent): Unit = {
    println("Crop Management clicked!")
    loadScene("CropManagement.fxml", "Crop Management")
  }

  @FXML
  private def handleGardenLayoutClick(event: MouseEvent): Unit = {
    println("Garden Layout clicked!")
    loadScene("GardenLayout.fxml", "Garden Layout")
  }

  @FXML
  private def handleTaskSchedulerClick(event: MouseEvent): Unit = {
    println("Task Scheduler clicked!")
    loadScene("TaskScheduler.fxml", "Task Scheduler")
  }

  @FXML
  private def handleHealthDiaryClick(event: MouseEvent): Unit = {
    println("Health Diary clicked!")
    loadScene("HealthDiary.fxml", "Health Diary")
  }

  @FXML
  private def handleInventoryClick(event: MouseEvent): Unit = {
    println("Inventory clicked!")
    loadScene("Inventory.fxml", "Inventory")
  }

  @FXML
  private def handleUserManagementClick(event: MouseEvent): Unit = {
    println("User Management clicked!")
    loadScene("UserManagement.fxml", "User Management")
  }

  // --- Helper method to load a new FXML scene ---
  private def loadScene(fxmlFileName: String, title: String): Unit = {
    try {
      // Assuming all FXML files for navigation are in the same package (`waiying.view`)
      val resource = getClass.getResource(s"/waiying/view/$fxmlFileName")
      if (resource == null) {
        throw new Exception(s"$fxmlFileName not found! Ensure it's in src/main/resources/waiying/view/")
      }
      val loader = new FXMLLoader(resource)
      val root: Parent = loader.load()

      val currentStage: Stage = dateTimeLabel.getScene.getWindow.asInstanceOf[Stage] // Use ScalaFX stage conversion
      currentStage.setScene(new Scene(root))
      currentStage.setTitle(title)
      currentStage.show()
      println(s"Successfully navigated to $title ($fxmlFileName).")
    } catch {
      case e: Exception => // Catching generic Exception to include resource not found cases
        e.printStackTrace()
        System.err.println(s"Error loading $fxmlFileName: ${e.getMessage}")
        new Alert(AlertType.Error) {
          initOwner(dateTimeLabel.getScene.getWindow.asInstanceOf[Stage]) // Use ScalaFX stage conversion
          title = "Navigation Error"
          headerText = s"Could not open $title page"
          contentText = s"An error occurred: ${e.getMessage}. Please check the FXML path."
        }.showAndWait()
    }
  }

  // Add a dispose method if there are any resources (like media players) that need explicit cleanup
  def dispose(): Unit = {
    println("DashboardController resources (if any) disposed.")
    // If you add any media players or other resources to this controller,
    // ensure you stop/dispose them here.
  }
}