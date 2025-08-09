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
import scalafx.scene.Scene
import scalafx.scene.layout.{AnchorPane => SfxAnchorPane} // This might become redundant if you completely switch to MainApp for navigation
import scalafx.animation.{FadeTransition, PauseTransition}
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, Text => SfxText}
import scalafx.util.Duration
import scala.util.Random
import waiying.model.User
import waiying.util.Database.given
import waiying.util.Session
import waiying.MainApp // <--- IMPORT MainApp HERE

class LoginController {

  @FXML private var backgroundMediaView: MediaView = null
  @FXML private var emailField: TextField = null
  @FXML private var passwordField: PasswordField = null
  @FXML private var loginButton: Button = null
  @FXML private var logoImageView: ImageView = null
  @FXML private var welcomeTextFlow: TextFlow = null
  @FXML private var welcomeMainText: javafx.scene.text.Text = null
  @FXML private var errorMessageLabel: Label = null
  @FXML private var signUpButton: Button = null
  @FXML private var dontHaveAccountText: javafx.scene.text.Text = null

  private var backgroundMediaPlayer: MediaPlayer = null
  private val random = new Random()

  @FXML
  def initialize(): Unit = {
    try {
      val media = new Media(getClass.getResource("/images/backgroundVideo.mp4").toExternalForm)
      backgroundMediaPlayer = new MediaPlayer(media)
      backgroundMediaPlayer.setCycleCount(MediaPlayer.INDEFINITE)
      backgroundMediaPlayer.setAutoPlay(true)
      backgroundMediaView.setPreserveRatio(false)
      backgroundMediaView.setMediaPlayer(backgroundMediaPlayer)
      backgroundMediaView.sceneProperty().addListener((_, _, newScene) => {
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
    val email = emailField.getText
    val password = passwordField.getText
    var errorMessage = ""

    if (email.isEmpty) {
      errorMessage += "Email cannot be empty!\n"
    } else if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) {
      errorMessage += "Invalid email format.\n"
    }

    if (password.isEmpty) {
      errorMessage += "Password cannot be empty!\n"
    }

    if (errorMessage.nonEmpty) {
      showError("Login Failed", "Validation Error", errorMessage)
      false
    } else true
  }

  @FXML
  def handleLogin(): Unit = {
    val email = emailField.getText
    val password = passwordField.getText

    if (isInputValid()) {
      User.findByEmailAndPassword(email, password) match {
        case Some(user) =>
          println(s"✅ Login successful for: ${user.fullName}")

          // Store session info
          Session.start(
            email = user.email,
            userRole = "USER",  // replace with actual role if you have it in DB
            userBranch = "MAIN" // replace with actual branch if you have it
          )

          errorMessageLabel.setVisible(false)
          passwordField.clear()

          // Navigate to dashboard
          MainApp.showDashboard()
          println("DEBUG: LoginController called MainApp.showDashboard()")

        case None =>
          showError("Login Failed", "Authentication Error", "Invalid email or password.")
          passwordField.clear()
      }
    } else {
      passwordField.clear()
    }
  }

  private def showError(titleStr: String, header: String, content: String): Unit = {
    // This is fine as it's creating a new alert window
    val alert = new Alert(AlertType.Error)
    alert.initOwner(new Stage(loginButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]))
    alert.setTitle(titleStr)
    alert.setHeaderText(header)
    alert.setContentText(content)
    alert.showAndWait()
  }

  @FXML
  def handleSignUp(event: ActionEvent): Unit = {
    // --- CHANGED: Use MainApp to show SignUp ---
    MainApp.showSignUp()
    println("DEBUG: LoginController called MainApp.showSignUp()") // Debug print to confirm call
    // No need to manually load FXML or change scene/title here, MainApp does it
  }

  @FXML
  def handleDontHaveAccount(event: MouseEvent): Unit = {
    val alert = new Alert(AlertType.Information)
    alert.initOwner(new Stage(dontHaveAccountText.getScene.getWindow.asInstanceOf[javafx.stage.Stage]))
    alert.setTitle("Information")
    alert.setHeaderText("No Account?")
    alert.setContentText("Please click the 'Sign Up' button below to register.")
    alert.showAndWait()
  }

  private def setupWelcomeTextAnimation(): Unit = {
    if (welcomeTextFlow == null) return

    if (welcomeMainText != null) {
      welcomeMainText.setText("")
      welcomeMainText.setVisible(false)
    }

    val textToDisplay = "Welcome to Urban Farming Management System!"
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

    val fadeOut = new FadeTransition(Duration(500), blinkText) {
      fromValue = 1.0
      toValue = 0.0
      cycleCount = FadeTransition.Indefinite
      autoReverse = true
    }
    typeText(0)
    fadeOut.play()
  }

  def dispose(): Unit = {
    if (backgroundMediaPlayer != null) {
      backgroundMediaPlayer.stop()
      backgroundMediaPlayer.dispose()
    }
    println("LoginController resources disposed.")
  }
}