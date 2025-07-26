package waiying.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import scalafx.scene.image.Image // Only import ScalaFX Image
import javafx.scene.image.{ImageView => JFXImageView} // Import JavaFX ImageView and alias it
import scalafx.stage.Stage
import scalafx.scene.image.ImageView // Keep this for ScalaFX ImageView usage

@FXML
class AboutController():
  // MODEL PROPERTY
  // STAGE PROPERTY
  var stage :Option[Stage]=None
  //RETURN PROPRTY
  var okClicked=false

  // Change this to JavaFX ImageView for FXML injection compatibility
  @FXML
  private var logoImageView: JFXImageView = null

  // This method is automatically called after the FXML fields are injected
  @FXML
  def initialize(): Unit = {
    // Load the image.
    // Replace "images/logo.png" with the actual path to your image relative to the resources folder.
    // For example, if your image is directly in src/main/resources, use "logo.png".
    // If it's in src/main/resources/my_app/images, use "/my_app/images/logo.png".
    try {
      // ScalaFX's implicit conversion allows you to treat JFXImageView as ScalaFX ImageView here
      val image = new Image(getClass.getResourceAsStream("/images/logo.png"))
      new ImageView(logoImageView).image = image // Explicitly wrap for ScalaFX API, or rely on implicits if in scope
    } catch {
      case e: Exception =>
        // Print an error if the image cannot be loaded.
        // In a production app, you might want to show a user-friendly message or a placeholder.
        println(s"Error loading image: ${e.getMessage}")
        e.printStackTrace()
    }
  }

  @FXML
  def handleClose(Action:ActionEvent):Unit=
    okClicked=true
    stage.foreach(x=>x.close())
