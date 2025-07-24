package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, PasswordField, TextField} // Added Label for errorMessageLabel
import javafx.scene.image.{Image, ImageView}
import javafx.scene.media.{Media, MediaPlayer, MediaView}
import javafx.scene.text.TextFlow
import javafx.beans.binding.Bindings // Import this for binding properties
import javafx.geometry.Pos // Import Pos for VBox alignment

class LoginController {

  @FXML
  private var backgroundMediaView: MediaView =null
  @FXML
  private var emailField: TextField = null
  @FXML
  private var passwordField: PasswordField = null
  @FXML
  private var loginButton: Button = null
  @FXML
  private var logoImageView: ImageView = null
  @FXML
  private var welcomeTextFlow: TextFlow = null // Still here, but might not be used
  @FXML
  private var welcomeMainText: javafx.scene.text.Text = null // Added fx:id to Text element
  @FXML
  private var errorMessageLabel: Label = null // Added for error messages

  @FXML
  def initialize(): Unit = {
    // Load background video
    try {
      val media = new Media(getClass.getResource("/images/backgroundVideo.mp4").toExternalForm)
      val player = new MediaPlayer(media)
      player.setCycleCount(MediaPlayer.INDEFINITE)
      player.setAutoPlay(true)

      // CRITICAL: Set preserveRatio to false for full screen fill
      // This will stretch the video if its aspect ratio doesn't match the window,
      // but it will eliminate black/white bars.
      backgroundMediaView.setPreserveRatio(false)
      backgroundMediaView.setMediaPlayer(player)


      // CRUCIAL: Bind MediaView size to its parent's scene dimensions
      // This ensures the video scales to fill the entire window.
      backgroundMediaView.sceneProperty().addListener((obs, oldScene, newScene) => {
        if (newScene != null) {
          // Bind to the scene's width and height directly for full coverage
          backgroundMediaView.fitWidthProperty().bind(newScene.widthProperty())
          backgroundMediaView.fitHeightProperty().bind(newScene.heightProperty())
        } else {
          // Unbind if scene becomes null (e.g., if the MediaView is removed)
          backgroundMediaView.fitWidthProperty().unbind()
          backgroundMediaView.fitHeightProperty().unbind()
        }
      })

    } catch {
      case e: Exception =>
        println(s"⚠️ Could not load video: ${e.getMessage}")
        e.printStackTrace() // Print stack trace for debugging
      // Consider setting a static background image or color as a fallback
    }

    // Load logo image
    try {
      val logo = new Image(getClass.getResourceAsStream("/images/logo.png"))
      logoImageView.setImage(logo)
    } catch {
      case e: Exception =>
        println(s"⚠️ Could not load logo: ${e.getMessage}")
        e.printStackTrace() // Print stack trace for debugging
      // Consider setting a placeholder image or a default color
    }
  }

  @FXML
  def handleLogin(): Unit = {
    val email = emailField.getText
    val password = passwordField.getText

    if (email == "admin@example.com" && password == "admin123") {
      println("✅ Login successful!")
      errorMessageLabel.setVisible(false)
      // TODO: Navigate to main application window
      // Example navigation (ensure MainApplication.fxml exists)
      /*
      import javafx.fxml.FXMLLoader
      import javafx.scene.Scene
      import javafx.stage.Stage
      import javafx.scene.Parent

      try {
          val fxmlLoader = new FXMLLoader(getClass.getResource("/waiying/view/MainApplication.fxml")) // Adjust path
          val parent: Parent = fxmlLoader.load()
          val scene = new Scene(parent)
          val stage: Stage = loginButton.getScene.getWindow.asInstanceOf[Stage]
          stage.setScene(scene)
          stage.setTitle("Urban Farming Management System - Main")
          stage.show()
      } catch {
          case e: Exception =>
              println(s"Error navigating to main application: ${e.getMessage}")
              e.printStackTrace()
      }
      */
    } else {
      println("❌ Invalid email or password.")
      errorMessageLabel.setText("Invalid email or password.")
      errorMessageLabel.setVisible(true)
      passwordField.clear()
    }
  }
}