package waiying.view

import javafx.fxml.{FXML, FXMLLoader, Initializable}
import javafx.scene.control.{CheckBox, Label}
import javafx.scene.input.MouseEvent
import java.net.URL
import java.util.ResourceBundle
import scalafx.application.Platform
import scalafx.stage.Stage // This import is fine if you need ScalaFX Stage elsewhere, but not for direct casting here
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future
import scalafx.Includes._
import waiying.MainApp // Import MainApp object

class DashboardController extends Initializable {

  @FXML private var dateTimeLabel: javafx.scene.control.Label = _
  @FXML private var logoutLabel: javafx.scene.control.Label = _
  @FXML private var waterTomatoCheckBox: javafx.scene.control.CheckBox = _
  @FXML private var waterSpinachCheckBox: javafx.scene.control.CheckBox = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    updateDateTime()
    startDateTimeUpdater()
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

  @FXML
  def handleLogoutClick(event: MouseEvent): Unit = {
    println("Logout clicked!")
    // Get the JavaFX Stage from the event source's scene's window
    val currentJavaFXStage = event.getSource.asInstanceOf[javafx.scene.Node].getScene.getWindow.asInstanceOf[javafx.stage.Stage]
    // Now convert it to ScalaFX Stage using implicit conversion from scalafx.Includes._
    val currentScalaFXStage: Stage = currentJavaFXStage
    currentScalaFXStage.close()
    // In a real application, you might want to navigate back to the login screen
    // MainApp.showLogin() // Example
  }

  @FXML
  def handleReminderChecked(event: javafx.event.ActionEvent): Unit = {
    val source = event.getSource.asInstanceOf[javafx.scene.control.CheckBox]
    println(s"Reminder '${source.getText}' checked: ${source.isSelected}")
  }

  /**
   * Handles the Crop Management module click.
   * Now calls MainApp.showCropManagement() for centralized navigation.
   */
  @FXML
  def handleCropManagementClick(event: MouseEvent): Unit = {
    println("Crop Management clicked! Requesting navigation to Crop Management page via MainApp.")
    // Directly call the centralized navigation method in MainApp.
    // The MainApp object holds the primary stage and manages scene changes.
    // No need to get the current stage or set its root here.
    MainApp.showCropManagement()
  }

  @FXML
  def handleGardenLayoutClick(event: MouseEvent): Unit = { println("Garden Layout clicked!")
    MainApp.showGardenLayout()
  }
  @FXML
  def handleTaskSchedulerClick(event: MouseEvent): Unit = { println("Task Scheduler clicked!")
    MainApp.showTaskScheduler()}
  @FXML
  def handleHealthDiaryClick(event: MouseEvent): Unit = { println("Health Diary clicked!")
    MainApp.showHealthDiary()}
  @FXML
  def handleInventoryClick(event: MouseEvent): Unit = { println("Inventory Management clicked!")
    MainApp.showInventoryManagement() }
  @FXML
  def handleProfileClick(event: MouseEvent): Unit = { println("Profileclicked!")
    MainApp.showProfile()}
}
