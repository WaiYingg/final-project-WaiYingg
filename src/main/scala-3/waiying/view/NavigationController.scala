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
import scalafx.scene.layout.HBox.sfxHBox2jfx
import scalafx.scene.control.ButtonBar.sfxButtonBar2jfx
import scalafx.scene.image.ImageView.sfxImageView2jfx
import scalafx.stage.Stage
import waiying.MainApp

import java.net.URL
import java.util.ResourceBundle

class NavigationController extends Initializable {

  // FXML injected elements
  // This will bind to the HBox with fx:id="NavigationHeader" in your FXML
  @FXML
  private var NavigationHeader: HBox = _

  // If headerHBox is indeed used elsewhere in a different FXML or part of this FXML,
  // and you need to control it from this same controller, you would keep it.
  // Based on your latest FXML snippet, the main navigation HBox is NavigationHeader.
  // If `headerHBox` is NOT in the FXML controlled by *this* controller, you can remove this line.
  // For now, I'll keep it as you stated it "still remain".
  @FXML
  private var headerHBox: HBox = _ // Keep this if it exists and is used in the FXML associated with this controller

  @FXML
  private var logoImageView: ImageView = _ // The logo image view

  @FXML
  private var cropManagementButton: ButtonBar = _
  @FXML
  private var gardenLayoutButton: ButtonBar = _
  @FXML
  private var taskSchedulerButton: ButtonBar = _
  @FXML
  private var healthDiaryButton: ButtonBar = _
  @FXML
  private var inventoryManagementButton: ButtonBar = _
  @FXML
  private var profileButton: ButtonBar = _
  @FXML
  private var logoutButton: ButtonBar = _


  /**
   * Called to initialize a controller after its root element has been completely processed.
   *
   * @param location The location used to resolve relative paths for the root object, or null if the location is not known.
   * @param resources The resources used to localize the root object, or null if the root object was not localized.
   */
  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("NavigationController initialized successfully!")

    // You can now use 'NavigationHeader' to reference the HBox containing your navigation items.
    // For example, if you wanted to change its background dynamically:
    // NavigationHeader.style = "-fx-background-color: lightblue;"

    // If headerHBox is also present and you need to interact with it:
    // if (headerHBox != null) {
    //   println("headerHBox is also injected and available.")
    // }
  }

  // --- Event Handlers for Navigation Items ---

  /**
   * Handles the click event on the application logo.
   * Typically navigates to the dashboard or home screen.
   */
  @FXML
  def handleDashboardClick(): Unit = {
    MainApp.showDashboard()
    println("Dashboard logo clicked!")
    // Implement your navigation logic here, e.g.:
    // val loader = new FXMLLoader(getClass.getResource("/path/to/Dashboard.fxml"))
    // val root = loader.load[javafx.scene.Parent]()
    // logoImageView.getScene.setRoot(root) // Assumes the logo is part of the scene that will be replaced
  }

  /**
   * Handles the click event on the "Crop Management" button.
   */
  @FXML
  def handleCropManagementClick(): Unit = {
    MainApp.showCropManagement()
    println("Crop Management button clicked!")
    // Add logic to navigate to the Crop Management section
  }

  /**
   * Handles the click event on the "Garden Layout" button.
   */
  @FXML
  def handleGardenLayoutClick(): Unit = {
    MainApp.showGardenLayout()
    println("Garden Layout button clicked!")
    // Add logic to navigate to the Garden Layout section
  }

  /**
   * Handles the click event on the "Task Scheduler" button.
   */
  @FXML
  def handleTaskSchedulerClick(): Unit = {
    MainApp.showTaskScheduler()
    println("Task Scheduler button clicked!")
    // Add logic to navigate to the Task Scheduler section
  }

  /**
   * Handles the click event on the "Health Diary" button.
   */
  @FXML
  def handleHealthDiaryClick(): Unit = {
    MainApp.showHealthDiary()
    println("Health Diary button clicked!")
    // Add logic to navigate to the Health Diary section
  }

  /**
   * Handles the click event on the "Inventory Management" button.
   */
  @FXML
  def handleInventoryManagementClick(): Unit = {
    MainApp.showInventoryManagement()
    println("Inventory Management button clicked!")
    // Add logic to navigate to the Inventory Management section
  }

  /**
   * Handles the click event on the "User Management" button.
   */
  @FXML
  def handleProfileClick(): Unit = {
    MainApp.showProfile()
    println("User Management button clicked!")
    // Add logic to navigate to the User Management section
  }

  /**
   * Handles the click event on the "Logout" button.
   * Typically logs the user out and returns to a login screen.
   */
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
      // Close current window
      val currentStage = event.getSource.asInstanceOf[javafx.scene.Node].getScene.getWindow.asInstanceOf[javafx.stage.Stage]
      currentStage.close()
      MainApp.showLogin()
    }
  }