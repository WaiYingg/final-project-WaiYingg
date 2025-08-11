package waiying.view

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.control.{Button, Label, PasswordField, TextField}
import scalafx.scene.control.Alert
import scalafx.stage.Stage
import scalafx.Includes.*
import javafx.scene.image.{Image, ImageView}
import javafx.scene.media.{Media, MediaPlayer, MediaView}
import javafx.scene.text.TextFlow
import scalafx.scene.control.Alert.AlertType
import javafx.event.ActionEvent
import javafx.scene.input.MouseEvent
import scalafx.animation.{PauseTransition, TranslateTransition}
import scalafx.util.Duration
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, FontWeight, Text as SfxText}
import scalafx.util.Duration

import scala.util.Random
import waiying.model.User
import waiying.util.Database.given
import waiying.MainApp

class SignUpController {

  @FXML
  private var backgroundMediaView: MediaView = null
  @FXML
  private var welcomeTextFlow: TextFlow = null
  @FXML
  private var logoImageView: ImageView = null

  @FXML
  private var fullNameField: TextField = null
  @FXML
  private var phoneNumberField: TextField = null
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

  private var backgroundMediaPlayer: MediaPlayer = _
  private val random = new Random()

  @FXML
  def initialize(): Unit = {
    try {
      val logo = new Image(getClass.getResourceAsStream("/images/Logo.png"))
      logoImageView.setImage(logo)
    } catch {
      case e: Exception =>
        println(s"⚠️ Could not load logo for Sign Up page: ${e.getMessage}")
        e.printStackTrace()
    }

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

    if (welcomeTextFlow != null) {
      setupWelcomeTextAnimation()
    }

    errorMessageLabel.setVisible(false)
  }

  def isInputValid(): Boolean = {
    var errorMessage = ""

    val fullName = fullNameField.getText
    val phoneNumber = phoneNumberField.getText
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
      val fullName = fullNameField.getText
      val phoneNumber = Option(phoneNumberField.getText).filter(_.nonEmpty)
      val email = emailField.getText
      val password = passwordField.getText

      if (User.findByEmail(email).isDefined) {
        showError("Email Already Used", "The provided email is already registered. Please login or use a different email.")
        return
      }

      val created = User.create(fullName, phoneNumber, email, password)

      if (created) {
        val scalaFxOwnerStage = new Stage(signUpButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage])
        new Alert(AlertType.Information) {
          initOwner(scalaFxOwnerStage)
          title = "Sign Up Successful!"
          headerText = "Account Created"
          contentText = s"Welcome, $fullName! Your account has been created."
        }.showAndWait()

        handleBackToLogin(null)
      } else {
        showError("Registration Failed", "An error occurred while creating your account. Please try again.")
      }
    }
  }

  private def showError(title: String, message: String): Unit = {
    val scalaFxOwnerStage = new Stage(signUpButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage])
    val alert = new Alert(AlertType.Error)
    alert.initOwner(scalaFxOwnerStage)
    alert.setTitle(title)
    alert.setHeaderText(title)
    alert.setContentText(message)
    alert.showAndWait()
  }

  @FXML
  def handleBackToLogin(event: MouseEvent): Unit = {
    println("Navigating back to Login page via MainApp.showLogin().")
    MainApp.showLogin()
  }



  private def setupWelcomeTextAnimation(): Unit = {
    if (welcomeTextFlow == null) {
      println("⚠️ Warning: welcomeTextFlow is null in SignUpController. Skipping animation setup.")
      return
    }

    val textToDisplay = "Join the Urban Farming Community!"

    val mainText = new SfxText(textToDisplay) {
      font = Font.font("Consolas", FontWeight.Bold, 25)
      fill = Color.White
      translateX = -300 
    }

    welcomeTextFlow.children.setAll(mainText)

    val slideIn = new TranslateTransition(Duration(1500), mainText) {
      fromX = -300
      toX = 0
    }

    val pause = new PauseTransition(Duration(3000)) // stay visible for 3 seconds

    val slideOut = new TranslateTransition(Duration(1500), mainText) {
      fromX = 0
      toX = -300
    }

    // Chain animations: slide in -> pause -> slide out
    slideIn.onFinished = _ => pause.play()
    pause.onFinished = _ => slideOut.play()
    slideOut.onFinished= _ =>slideIn.play()
    slideIn.play()
  }



  def dispose(): Unit = {
    if (backgroundMediaPlayer != null) {
      backgroundMediaPlayer.stop()
      backgroundMediaPlayer.dispose()
    }
    println("SignUpController resources disposed.")
  }
}
