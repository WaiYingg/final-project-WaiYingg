package waiying

import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes.*
import scalafx.stage.Modality.ApplicationModal
import scalafx.stage.Stage
import waiying.view.AboutController

import java.net.URL

object MainApp extends JFXApp3:
  var rootPane: Option[javafx.scene.layout.BorderPane] = None // Global reference to root layout

  override def start(): Unit = {
    val rootLayoutResource: URL = getClass.getResource("/waiying/view/rootLayout.fxml")
    val loader = new FXMLLoader(rootLayoutResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()
    rootPane = Option(loader.getRoot[javafx.scene.layout.BorderPane]()) // Initialize global root pane

    stage = new PrimaryStage():
      title = "Ying's Urban Farming Management System"
      minWidth = 900
      minHeight = 600

      scene = new Scene():
        root = rootLayout

    showLogin() // Load login as the first window
  }

  def showLogin(): Unit =
    val login = getClass.getResource("/waiying/view/Login.fxml")
    val loader = new FXMLLoader(login)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))

  def showAbout(): Boolean =
    val about = getClass.getResource("/waiying/view/About.fxml")
    val loader = new FXMLLoader(about)
    loader.load()
    val pane = loader.getRoot[javafx.scene.control.SplitPane]()

    val mywindow = new Stage()
    mywindow.initOwner(stage) // Make sure 'stage' isn't circular
    mywindow.initModality(ApplicationModal)
    mywindow.title = "About"
    mywindow.scene = new Scene(pane) // Direct constructor

    val ctrl = loader.getController[AboutController]()
    ctrl.stage = Option(mywindow)
    mywindow.showAndWait() //pop up
    ctrl.okClicked
