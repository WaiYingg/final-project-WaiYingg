package waiying

import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes.*
import scalafx.stage.Modality.ApplicationModal
import scalafx.stage.Stage
import waiying.view.{AboutController, LoginController, DashboardController, CropManagementController} // Import CropManagementController

import java.net.URL

object MainApp extends JFXApp3:
  var rootPane: Option[javafx.scene.layout.BorderPane] = None // Global reference to root layout
  private var primaryStage: PrimaryStage = _ // Reference to the primary stage

  override def start(): Unit = {
    // Store the primary stage reference
    primaryStage = new PrimaryStage()

    val rootLayoutResource: URL = getClass.getResource("/waiying/view/rootLayout.fxml")
    if (rootLayoutResource == null) {
      throw new RuntimeException("rootLayout.fxml not found! Please ensure it's in src/main/resources/waiying/view/")
    }

    val loader = new FXMLLoader(rootLayoutResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()
    rootPane = Option(rootLayout) // Initialize global root pane with the loaded layout

    primaryStage.title = "Ying's Urban Farming Management System"
    primaryStage.minWidth = 1200
    primaryStage.minHeight = 650
    primaryStage.maxWidth = 1200
    primaryStage.maxHeight = 650
    primaryStage.scene = new Scene(rootLayout)

    stage = primaryStage // Set the JFXApp3 stage

    showLogin() // Load login as the first window
  }

  /**
   * Shows the login scene in the center of the root layout.
   * This method also passes a reference to MainApp to the LoginController
   * so it can call navigation methods on MainApp.
   */
  def showLogin(): Unit = {
    val loginResource: URL = getClass.getResource("/waiying/view/Login.fxml")
    if (loginResource == null) {
      throw new RuntimeException("Login.fxml not found! Please ensure it's in src/main/resources/waiying/view/")
    }
    val loader = new FXMLLoader(loginResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()

    // Get the controller and set a reference to MainApp
    val controller = loader.getController[LoginController]()
    // You would typically pass a callback or a more specific interface
    // For simplicity, we'll assume LoginController can take a MainApp reference.
    // If LoginController needs a reference to MainApp, you would add a setter in LoginController:
    // controller.setMainApp(this) // This requires a `setMainApp` method in LoginController

    rootPane.foreach(_.setCenter(pane))
    primaryStage.title = "Urban Farming System - Login"
  }

  /**
   * Shows the dashboard scene in the center of the root layout.
   */
  def showDashboard(): Unit = {
    val dashboardResource: URL = getClass.getResource("/waiying/view/Dashboard.fxml")
    if (dashboardResource == null) {
      throw new RuntimeException("Dashboard.fxml not found! Please ensure it's in src/main/resources/waiying/view/")
    }
    val loader = new FXMLLoader(dashboardResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()

    // Optionally get the controller if you need to pass data or initialize further
    // val controller = loader.getController[DashboardController]()
    // controller.setMainApp(this) // If DashboardController needs MainApp reference

    rootPane.foreach(_.setCenter(pane))
    primaryStage.title = "Urban Farming System - Dashboard"
  }

  /**
   * Shows the sign-up scene in the center of the root layout.
   */
  def showSignUp(): Unit = {
    val signUpResource: URL = getClass.getResource("/waiying/view/SignUp.fxml")
    if (signUpResource == null) {
      throw new RuntimeException("SignUp.fxml not found! Please ensure it's in src/main/resources/waiying/view/")
    }
    val loader = new FXMLLoader(signUpResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()

    // Optionally get the controller if you need to pass data or initialize further
    // val controller = loader.getController[SignUpController]() // Assuming you have a SignUpController
    // controller.setMainApp(this) // If SignUpController needs MainApp reference

    rootPane.foreach(_.setCenter(pane))
    primaryStage.title = "Urban Farming System - Sign Up"
  }

  /**
   * Shows the Crop Management scene in the center of the root layout.
   * This method loads YourMainScreen.fxml, which is controlled by CropManagementController.
   */
  def showCropManagement(): Unit = {
    val cropManagementResource: URL = getClass.getResource("/waiying/view/CropManagement.fxml") // Assuming this FXML is in resources root
    if (cropManagementResource == null) {
      throw new RuntimeException("YourMainScreen.fxml not found! Please ensure it's in src/main/resources/")
    }
    val loader = new FXMLLoader(cropManagementResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()

    // Optionally get the controller if you need to pass data or initialize further
    // val controller = loader.getController[CropManagementController]()
    // controller.setMainApp(this) // If CropManagementController needs MainApp reference

    rootPane.foreach(_.setCenter(pane))
    primaryStage.title = "Urban Farming System - Crop Management"
  }

  def showAbout(): Boolean = {
    val about = getClass.getResource("/waiying/view/About.fxml")
    if (about == null) {
      throw new RuntimeException("About.fxml not found! Please ensure it's in src/main/resources/waiying/view/")
    }
    val loader = new FXMLLoader(about)
    loader.load()
    val pane = loader.getRoot[javafx.scene.control.SplitPane]()

    val mywindow = new Stage()
    mywindow.initOwner(primaryStage) // Use the stored primaryStage
    mywindow.initModality(ApplicationModal)
    mywindow.title = "About"
    mywindow.scene = new Scene(pane) // Direct constructor

    val ctrl = loader.getController[AboutController]()
    ctrl.stage = Option(mywindow)
    mywindow.showAndWait() //pop up
    ctrl.okClicked
  }
