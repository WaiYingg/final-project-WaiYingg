package waiying
import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes.*
import java.net.URL


object MainApp extends JFXApp3:
  override def start(): Unit = {
    val rootLayoutResource: URL = getClass.getResource("view/rootLayout.fxml")
    val loader=new FXMLLoader(rootLayoutResource)
    val rootLayout=loader.load[javafx.scene.layout.BorderPane]()
    stage = new PrimaryStage():
      title="Urban Farming Management System"
      scene= new Scene():
        root = rootLayout


  }
