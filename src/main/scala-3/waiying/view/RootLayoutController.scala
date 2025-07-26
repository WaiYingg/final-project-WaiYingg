package waiying.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import waiying.MainApp

@FXML
class RootLayoutController():
  def handleClose(action:ActionEvent): Unit=
    System.exit(0)

  @FXML
  def handleAbout(action:ActionEvent):Unit=
    MainApp.showAbout()