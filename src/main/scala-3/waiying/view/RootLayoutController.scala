package waiying.view

import javafx.event.ActionEvent
import javafx.fxml.FXML

@FXML
class RootLayoutController():
  def handleClose(action:ActionEvent): Unit=
    System.exit(0)