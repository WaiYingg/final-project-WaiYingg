package waiying.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import scalafx.scene.image.Image
import javafx.scene.image.{ImageView => JFXImageView}
import scalafx.stage.Stage
import scalafx.scene.image.ImageView

@FXML
class AboutController():
  var stage: Option[Stage] = None
  var okClicked = false

  @FXML
  private var logoImageView: JFXImageView = null

  @FXML
  def initialize(): Unit =
    try
      val image = new Image(getClass.getResourceAsStream("/images/logo.png"))
      new ImageView(logoImageView).image = image
    catch
      case e: Exception =>
        println(s"Error loading image: ${e.getMessage}")
        e.printStackTrace()

  @FXML
  def handleClose(Action: ActionEvent): Unit =
    okClicked = true
    stage.foreach(x => x.close())
