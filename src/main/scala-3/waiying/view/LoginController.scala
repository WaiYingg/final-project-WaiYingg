package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, PasswordField, TextField}
import javafx.scene.image.{Image, ImageView}
import javafx.scene.media.{Media, MediaPlayer, MediaView}
import javafx.scene.text.TextFlow

class LoginController {

  @FXML private var backgroundMediaView: MediaView = _
  @FXML private var emailField: TextField = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var loginButton: Button = _
  @FXML private var logoImageView: ImageView = _
  @FXML private var welcomeTextFlow: TextFlow = _

  @FXML
  def initialize(): Unit = {
    // Load background video
    try {
      val media = new Media(getClass.getResource("/images/backgroundVideo.mp4").toExternalForm)
      val player = new MediaPlayer(media)
      player.setCycleCount(MediaPlayer.INDEFINITE)
      player.setAutoPlay(true)
      backgroundMediaView.setMediaPlayer(player)
    } catch {
      case e: Exception =>
        println(s"⚠️ Could not load video: ${e.getMessage}")
    }

    // Load logo image
    try {
      val logo = new Image(getClass.getResourceAsStream("/images/logo.png"))
      logoImageView.setImage(logo)
    } catch {
      case e: Exception =>
        println(s"⚠️ Could not load logo: ${e.getMessage}")
    }
  }

  @FXML
  def handleLogin(): Unit = {
    val email = emailField.getText
    val password = passwordField.getText

    if (email == "admin@example.com" && password == "admin123") {
      println("✅ Login successful!")
    } else {
      println("❌ Invalid email or password.")
    }
  }
}
