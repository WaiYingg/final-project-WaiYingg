package waiying.view

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.control.{Button, Label, PasswordField, TextField}
import scalafx.scene.control.Alert
import scalafx.stage.Stage
import scalafx.Includes.*
import javafx.scene.image.{Image, ImageView}
import javafx.scene.media.{Media, MediaPlayer, MediaView}
import javafx.scene.text.TextFlow
import javafx.beans.binding.Bindings
import scalafx.scene.control.Alert.AlertType
import javafx.event.ActionEvent
import javafx.scene.input.MouseEvent
import javafx.scene.text.Text // Import for Text element

// Imports for loading new scenes
import scalafx.scene.Scene
import scalafx.scene.layout.{Pane, AnchorPane => SfxAnchorPane} // Import ScalaFX AnchorPane and alias it
// Imports for the new TextFlow animation
import scalafx.animation.{FadeTransition, PauseTransition}
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, Text => SfxText} // Alias ScalaFX Text to avoid conflict
import scalafx.util.Duration
import scala.util.Random

class LoginController {

  @FXML
  private var backgroundMediaView: MediaView = null
  @FXML
  private var emailField: TextField = null
  @FXML
  private var passwordField: PasswordField = null
  @FXML
  private var loginButton: Button = null
  @FXML
  private var logoImageView: ImageView = null
  @FXML
  private var welcomeTextFlow: TextFlow = null
  @FXML
  private var welcomeMainText: javafx.scene.text.Text = null // Keep this as JavaFX Text
  @FXML
  private var errorMessageLabel: Label = null
  @FXML
  private var signUpButton: Button = null // FXML injected for the Sign Up button
  @FXML
  private var dontHaveAccountText: javafx.scene.text.Text = null // FXML injected for the "Don't have an account?" text

  private var backgroundMediaPlayer: MediaPlayer = _
  private val random = new Random()

  @FXML
  def initialize(): Unit = {
    // ... (rest of initialize method remains unchanged) ...

    try {
      val media = new Media(getClass.getResource("/images/backgroundVideo.mp4").toExternalForm)
      backgroundMediaPlayer = new MediaPlayer(media)
      backgroundMediaPlayer.setCycleCount(MediaPlayer.INDEFINITE)
      backgroundMediaPlayer.setAutoPlay(true)

      backgroundMediaView.setPreserveRatio(false)
      backgroundMediaView.setMediaPlayer(backgroundMediaPlayer)

      backgroundMediaView.sceneProperty().addListener((obs, oldScene, newScene) => {
        if (newScene != null) {
          backgroundMediaView.fitWidthProperty().bind(newScene.widthProperty())
          backgroundMediaView.fitHeightProperty().bind(newScene.heightProperty())
        } else {
          backgroundMediaView.fitWidthProperty().unbind()
          backgroundMediaView.fitHeightProperty().unbind()
        }
      })

    } catch {
      case e: Exception =>
        println(s"⚠️ Could not load video: ${e.getMessage}")
        e.printStackTrace()
    }

    try {
      val logo = new Image(getClass.getResourceAsStream("/images/logo.png"))
      logoImageView.setImage(logo)
    } catch {
      case e: Exception =>
        println(s"⚠️ Could not load logo: ${e.getMessage}")
        e.printStackTrace()
    }

    errorMessageLabel.setVisible(false)

    setupWelcomeTextAnimation()
  }

  def isInputValid(): Boolean = {
    // ... (rest of isInputValid method remains unchanged) ...
    var errorMessage = ""
    val email = emailField.getText
    val password = passwordField.getText

    if (email.isEmpty) {
      errorMessage += "Email cannot be empty!\n"
    } else if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) {
      errorMessage += "Invalid email format (e.g., name@example.com, must include '@' and a domain like '.com').\n"
    }

    if (password.isEmpty) {
      errorMessage += "Password cannot be empty!\n"
    }

    if (errorMessage.isEmpty) {
      if (email != "ying@email.com" || password != "ying123") {
        errorMessage += "Invalid email or password."
      }
    }

    if (errorMessage.isEmpty) {
      true
    } else {
      val javaFxOwnerStage: javafx.stage.Stage = loginButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
      val scalaFxOwnerStage: Stage = new Stage(javaFxOwnerStage)

      val alert = new Alert(AlertType.Error)
      alert.initOwner(scalaFxOwnerStage)
      alert.setTitle("Login Failed")
      alert.setHeaderText("Please correct login fields")
      alert.setContentText(errorMessage)
      alert.showAndWait()
      false
    }
  }

  @FXML
  def handleLogin(): Unit = {
    if (isInputValid()) {
      println("✅ Login successful! Navigating to Dashboard.")
      errorMessageLabel.setVisible(false)
      passwordField.clear()

      try {
        // Load the Dashboard FXML
        val resource = getClass.getResource("/waiying/view/Dashboard.fxml") // Ensure this path is correct
        if (resource == null) {
          throw new Exception("Dashboard.fxml not found! Please ensure it's in src/main/resources/waiying/view/")
        }
        val loader = new FXMLLoader(resource)
        val javaFxDashboardPane: javafx.scene.layout.AnchorPane = loader.load()
        val dashboardPane: SfxAnchorPane = new SfxAnchorPane(javaFxDashboardPane)

        // Get the current stage from the button's scene
        val currentStage = loginButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]

        // Set the new scene on the current stage
        currentStage.setScene(new Scene(dashboardPane))
        currentStage.setTitle("Urban Farming System - Dashboard") // Set a new title for the dashboard
        println("Successfully navigated to Dashboard.")

      } catch {
        case e: Exception =>
          println(s"Error loading Dashboard page: ${e.getMessage}")
          e.printStackTrace()
          // Show an error alert to the user
          val javaFxOwnerStage: javafx.stage.Stage = loginButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
          val scalaFxOwnerStage: Stage = new Stage(javaFxOwnerStage)
          new Alert(AlertType.Error) {
            initOwner(scalaFxOwnerStage)
            title = "Navigation Error"
            headerText = "Could not open Dashboard page"
            contentText = s"An error occurred: ${e.getMessage}. Please check the FXML path."
          }.showAndWait()
      }
    } else {
      passwordField.clear()
    }
  }

  // UPDATED: Handler for "Sign Up" button to load SignUp page
  @FXML
  def handleSignUp(event: ActionEvent): Unit = {
    println("Sign Up button clicked! Attempting to load Sign Up page.")
    try {
      // Load the SignUp FXML - CORRECTED PATH TO "SignUp.fxml"
      val resource = getClass.getResource("/waiying/view/SignUp.fxml")
      if (resource == null) {
        throw new Exception("SignUp.fxml not found! Please ensure it's in src/main/resources/waiying/view/")
      }
      val loader = new FXMLLoader(resource)
      // FIX: Explicitly cast to JavaFX AnchorPane and then wrap in ScalaFX AnchorPane
      val javaFxSignUpPane: javafx.scene.layout.AnchorPane = loader.load()
      val signUpPane: SfxAnchorPane = new SfxAnchorPane(javaFxSignUpPane)


      // Get the current stage from the button's scene
      val currentStage = signUpButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]

      // Set the new scene on the current stage
      currentStage.setScene(new Scene(signUpPane))
      currentStage.setTitle("Sign Up for Urban Farming System") // Set a new title for the sign-up page

      // Optionally, if you have a controller for SignUpView, you can get it here:
      // val signUpController = loader.getController[SignUpController]()
      // signUpController.setStage(new Stage(currentStage)) // Pass the stage if needed
      println("Successfully navigated to Sign Up page.")

    } catch {
      case e: Exception =>
        println(s"Error loading Sign Up page: ${e.getMessage}")
        e.printStackTrace()
        // Show an error alert to the user
        val javaFxOwnerStage: javafx.stage.Stage = signUpButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
        val scalaFxOwnerStage: Stage = new Stage(javaFxOwnerStage)
        new Alert(AlertType.Error) {
          initOwner(scalaFxOwnerStage)
          title = "Navigation Error"
          headerText = "Could not open Sign Up page"
          contentText = s"An error occurred: ${e.getMessage}. Please check the FXML path."
        }.showAndWait()
    }
  }

  // NEW: Handler for "Don't have an account?" text click
  @FXML
  def handleDontHaveAccount(event: MouseEvent): Unit = {
    println("Don't have an account? text clicked!")
    // This could also navigate to the registration page,
    // or perhaps just highlight the "Sign Up" button.
    val javaFxOwnerStage: javafx.stage.Stage = dontHaveAccountText.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
    val scalaFxOwnerStage: Stage = new Stage(javaFxOwnerStage)
    new Alert(AlertType.Information) {
      initOwner(scalaFxOwnerStage)
      title = "Information"
      headerText = "No Account?"
      contentText = "Please click the 'Sign Up' button below to register."
    }.showAndWait()
  }


  private def setupWelcomeTextAnimation(): Unit = {
    if (welcomeTextFlow == null) {
      println("⚠️ Warning: welcomeTextFlow is null. Ensure fx:id=\"welcomeTextFlow\" is defined and linked in your FXML.")
      return
    }

    if (welcomeMainText != null) {
      welcomeMainText.setText("")
      welcomeMainText.setVisible(false)
    }

    val textToDisplay = "Welcome to Urban Farming Management System!"
    val underscore = "|"

    val mainText = new SfxText("") { // Use SfxText for ScalaFX Text
      font = Font.font("Consolas", 25)
      fill = Color.White
    }

    val blinkText = new SfxText(underscore) { // Use SfxText for ScalaFX Text
      font = Font.font("Arial", 28)
      fill = Color.Beige
      opacity = 0.0
    }

    welcomeTextFlow.children.setAll(mainText, blinkText)

    def randomDelay(min: Int, max: Int): Duration =
      Duration(random.nextInt(max - min + 1) + min)

    def typeText(index: Int): Unit = {
      if (index <= textToDisplay.length) {
        mainText.text = textToDisplay.substring(0, index)
        blinkText.opacity = 1.0
        new PauseTransition(randomDelay(20, 150)) {
          onFinished = _ => typeText(index + 1)
        }.play()
      } else {
        new PauseTransition(Duration(1000)) {
          onFinished = _ => deleteText(textToDisplay.length)
        }.play()
      }
    }

    def deleteText(index: Int): Unit = {
      if (index >= 0) {
        mainText.text = textToDisplay.substring(0, index)
        blinkText.opacity = 1.0
        new PauseTransition(randomDelay(20, 50)) {
          onFinished = _ => deleteText(index - 1)
        }.play()
      } else {
        blinkText.opacity = 0.0
        new PauseTransition(Duration(1000)) {
          onFinished = _ => typeText(0)
        }.play()
      }
    }

    def startBlinkingUnderscore(): Unit = {
      val fadeOut = new FadeTransition(Duration(500), blinkText) {
        fromValue = 1.0
        toValue = 0.0
        cycleCount = FadeTransition.Indefinite
        autoReverse = true
      }
      fadeOut.play()
    }

    typeText(0)
    startBlinkingUnderscore()
  }

  def dispose(): Unit = {
    if (backgroundMediaPlayer != null) {
      backgroundMediaPlayer.stop()
      backgroundMediaPlayer.dispose()
    }
    println("LoginController resources disposed.")
  }
}
