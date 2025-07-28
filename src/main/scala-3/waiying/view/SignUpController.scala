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

// Imports for the TextFlow animation (if reused)
import scalafx.animation.{FadeTransition, PauseTransition}
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, Text => SfxText} // Alias ScalaFX Text to avoid conflict
import scalafx.util.Duration
import scala.util.Random

class SignUpController {

  // FXML injected UI elements
  @FXML
  private var backgroundMediaView: MediaView = null // Optional, if you reuse the video background
  @FXML
  private var welcomeTextFlow: TextFlow = null // Optional, if you reuse the welcome text animation
  @FXML
  private var logoImageView: ImageView = null

  @FXML
  private var fullNameField: TextField = null
  @FXML
  private var phoneNumberField: TextField = null // Optional field
  @FXML
  private var emailField: TextField = null
  @FXML
  private var passwordField: PasswordField = null
  @FXML
  private var confirmPasswordField: PasswordField = null
  @FXML
  private var errorMessageLabel: Label = null

  @FXML
  private var signUpButton: Button = null
  @FXML
  private var backToLoginText: javafx.scene.text.Text = null

  private var backgroundMediaPlayer: MediaPlayer = _ // For video background, if used
  private val random = new Random() // For welcome text animation, if used


  @FXML
  def initialize(): Unit = {
    // Initialize logo
    try {
      val logo = new Image(getClass.getResourceAsStream("/images/Logo.png"))
      logoImageView.setImage(logo)
    } catch {
      case e: Exception =>
        println(s"⚠️ Could not load logo for Sign Up page: ${e.getMessage}")
        e.printStackTrace()
    }

    // Initialize background video (if backgroundMediaView is present in FXML)
    if (backgroundMediaView != null) {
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
          println(s"⚠️ Could not load video for Sign Up page: ${e.getMessage}")
          e.printStackTrace()
      }
    }

    // Initialize welcome text animation (if welcomeTextFlow is present in FXML)
    if (welcomeTextFlow != null) {
      setupWelcomeTextAnimation()
    }

    errorMessageLabel.setVisible(false)
  }

  // Input validation for sign-up form
  def isInputValid(): Boolean = {
    var errorMessage = ""

    val fullName = fullNameField.getText
    val phoneNumber = phoneNumberField.getText // Optional, so no strict validation here unless needed
    val email = emailField.getText
    val password = passwordField.getText
    val confirmPassword = confirmPasswordField.getText

    if (fullName.isEmpty) {
      errorMessage += "Full Name cannot be empty!\n"
    }

    if (email.isEmpty) {
      errorMessage += "Email cannot be empty!\n"
    } else if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) {
      errorMessage += "Invalid email format (e.g., name@example.com, must include '@' and a domain like '.com').\n"
    }

    if (password.isEmpty) {
      errorMessage += "Password cannot be empty!\n"
    } else if (password.length < 6) {
      errorMessage += "Password must be at least 6 characters long.\n"
    }

    if (confirmPassword.isEmpty) {
      errorMessage += "Confirm Password cannot be empty!\n"
    } else if (password != confirmPassword) {
      errorMessage += "Passwords do not match!\n"
    }

    if (errorMessage.isEmpty) {
      true
    } else {
      val javaFxOwnerStage: javafx.stage.Stage = signUpButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
      val scalaFxOwnerStage: Stage = new Stage(javaFxOwnerStage)

      val alert = new Alert(AlertType.Error)
      alert.initOwner(scalaFxOwnerStage)
      alert.setTitle("Sign Up Failed")
      alert.setHeaderText("Please correct the following errors:")
      alert.setContentText(errorMessage)
      alert.showAndWait()
      false
    }
  }

  @FXML
  def handleSignUp(event: ActionEvent): Unit = {
    if (isInputValid()) {
      println("✅ Sign Up form is valid!")
      // Here, you would typically send the user data to a backend service for registration.
      // For now, we'll just show a success message.
      val javaFxOwnerStage: javafx.stage.Stage = signUpButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
      val scalaFxOwnerStage: Stage = new Stage(javaFxOwnerStage)

      new Alert(AlertType.Information) {
        initOwner(scalaFxOwnerStage)
        title = "Sign Up Successful!"
        headerText = "Account Created"
        contentText = s"Welcome, ${fullNameField.getText}! Your account has been created."
      }.showAndWait()

      // After successful sign-up, you might want to navigate back to the login page
      // or directly to the main application dashboard.
      handleBackToLogin(null) // Navigate back to login
    } else {
      println("❌ Sign Up form has validation errors.")
      // Error message is already displayed by isInputValid()
    }
  }

  @FXML
  def handleBackToLogin(event: MouseEvent): Unit = {
    println("Navigating back to Login page.")
    try {
      // Corrected FXML path from "LoginView.fxml" to "Login.fxml"
      val resource = getClass.getResource("/waiying/view/Login.fxml")
      if (resource == null) {
        throw new Exception("Login.fxml not found! Please ensure it's in src/main/resources/waiying/view/")
      }
      val loader = new FXMLLoader(resource)
      // Explicitly cast to JavaFX AnchorPane and then wrap in ScalaFX AnchorPane
      val javaFxLoginPane: javafx.scene.layout.AnchorPane = loader.load()
      val loginPane: SfxAnchorPane = new SfxAnchorPane(javaFxLoginPane)


      val currentStage = backToLoginText.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
      currentStage.setScene(new Scene(loginPane))
      currentStage.setTitle("Urban Farming Management System - Login")

      // Dispose of resources if the LoginController has a dispose method
      // (You might need to pass the controller instance if you want to call its dispose method)
      // val loginController = loader.getController[LoginController]()
      // if (loginController != null) loginController.dispose()

    } catch {
      case e: Exception =>
        println(s"Error loading Login page: ${e.getMessage}")
        e.printStackTrace()
        val javaFxOwnerStage: javafx.stage.Stage = backToLoginText.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
        val scalaFxOwnerStage: Stage = new Stage(javaFxOwnerStage)
        new Alert(AlertType.Error) {
          initOwner(scalaFxOwnerStage)
          title = "Navigation Error"
          headerText = "Could not open Login page"
          contentText = s"An error occurred: ${e.getMessage}. Please check the FXML path."
        }.showAndWait()
    }
  }

  // Reusing the welcome text animation from LoginController
  private def setupWelcomeTextAnimation(): Unit = {
    if (welcomeTextFlow == null) {
      println("⚠️ Warning: welcomeTextFlow is null in SignUpController. Skipping animation setup.")
      return
    }

    // You might want to adjust the text for the sign-up page
    val textToDisplay = "Join the Urban Farming Community!"
    val underscore = "|"

    val mainText = new SfxText("") {
      font = Font.font("Consolas", 25)
      fill = Color.White
    }

    val blinkText = new SfxText(underscore) {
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
    println("SignUpController resources disposed.")
  }
}
