package waiying.view

import javafx.fxml.FXML
import javafx.fxml.Initializable
import javafx.scene.layout.HBox
import javafx.scene.control.ButtonBar
import javafx.scene.image.ImageView
import javafx.scene.input.MouseEvent
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import scalafx.stage.Stage
import waiying.MainApp

import java.net.URL
import java.util.ResourceBundle

class NavigationController extends Initializable {

  @FXML private var NavigationHeader: HBox = _
  @FXML private var headerHBox: HBox = _       // Keep if used in FXML
  @FXML private var logoImageView: ImageView = _

  @FXML private var cropManagementButton: ButtonBar = _
  @FXML private var gardenLayoutButton: ButtonBar = _
  @FXML private var taskSchedulerButton: ButtonBar = _
  @FXML private var healthDiaryButton: ButtonBar = _
  @FXML private var inventoryManagementButton: ButtonBar = _
  @FXML private var profileButton: ButtonBar = _
  @FXML private var logoutButton: ButtonBar = _

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("NavigationController initialized successfully!")
  }

  @FXML def handleDashboardClick(): Unit = {
    MainApp.showDashboard()
    println("Dashboard logo clicked!")
  }

  @FXML def handleCropManagementClick(): Unit = {
    MainApp.showCropManagement()
    println("Crop Management button clicked!")
  }

  @FXML def handleGardenLayoutClick(): Unit = {
    MainApp.showGardenLayout()
    println("Garden Layout button clicked!")
  }

  @FXML def handleTaskSchedulerClick(): Unit = {
    MainApp.showTaskScheduler()
    println("Task Scheduler button clicked!")
  }

  @FXML def handleHealthDiaryClick(): Unit = {
    MainApp.showHealthDiary()
    println("Health Diary button clicked!")
  }

  @FXML def handleInventoryManagementClick(): Unit = {
    MainApp.showInventoryManagement()
    println("Inventory Management button clicked!")
  }

  @FXML def handleProfileClick(): Unit = {
    MainApp.showProfile()
    println("User Management button clicked!")
  }

  @FXML
  def handleLogoutClick(event: MouseEvent): Unit = {
    println("Logout clicked!")

    val alert = new Alert(AlertType.Information) {
      initOwner(MainApp.stage)
      title = "Logout"
      headerText = None
      contentText = "Logout successfully. Thank you for using this system."
    }

    alert.showAndWait().foreach { _ =>
      MainApp.showLogin()
    }
  }
}
