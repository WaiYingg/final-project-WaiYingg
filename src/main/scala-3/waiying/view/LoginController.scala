package waiying.view

import javafx.fxml.FXML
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
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, FontWeight, Text => SfxText}
import scala.util.Random
import waiying.model.User
import waiying.util.Database.given
import waiying.util.Session
import waiying.MainApp
import animatefx.animation.SlideInLeft

class LoginController {

  @FXML private var backgroundMediaView: MediaView = _
  @FXML private var emailField: TextField = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var loginButton: Button = _
  @FXML private var logoImageView: ImageView = _
  @FXML private var welcomeTextFlow: TextFlow = _
  @FXML private var welcomeMainText: javafx.scene.text.Text = _
  @FXML private var errorMessageLabel: Label = _
  @FXML private var signUpButton: Button = _
  @FXML private var dontHaveAccountText: javafx.scene.text.Text = _

  private var backgroundMediaPlayer: MediaPlayer = _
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

  private def setupWelcomeTextAnimation(): Unit = {
    if (welcomeTextFlow == null) return

    val textToDisplay = "Welcome to Ying's Urban Farming Management System!"
    val mainText = new SfxText(textToDisplay) {
      styleClass += "welcome-text"
    }
    welcomeTextFlow.getChildren.setAll(mainText)

    def playAnimation(): Unit = {
      val anim = new SlideInLeft(mainText)
      anim.setSpeed(0.3)
      anim.setOnFinished(_ => {
        Thread.sleep(1500)
        playAnimation()
      })
      anim.play()
    }

    playAnimation()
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
          Session.start(email = user.email, userRole = "USER", userBranch = "MAIN")
          errorMessageLabel.setVisible(false)
          passwordField.clear()
          MainApp.showDashboard()

        case None =>
          showError("Login Failed", "Authentication Error", "Invalid email or password.")
          passwordField.clear()
      }
    } else {
      passwordField.clear()
    }
  }

  private def showError(titleStr: String, header: String, content: String): Unit = {
    val alert = new Alert(AlertType.Error)
    alert.initOwner(new Stage(loginButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]))
    alert.setTitle(titleStr)
    alert.setHeaderText(header)
    alert.setContentText(content)
    alert.showAndWait()
  }

  @FXML
  def handleSignUp(event: ActionEvent): Unit = {
    MainApp.showSignUp()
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

  def dispose(): Unit = {
    if (backgroundMediaPlayer != null) {
      backgroundMediaPlayer.stop()
      backgroundMediaPlayer.dispose()
    }
  }
}
