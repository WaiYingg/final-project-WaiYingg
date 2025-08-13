package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Alert, PasswordField, TextField}
import waiying.model.User
import waiying.util.Session
import scalikejdbc._

class ProfileController {

  @FXML private var fullNameField: TextField = null
  @FXML private var phoneNumberField: TextField = null
  @FXML private var emailField: TextField = null
  @FXML private var passwordField: PasswordField = null


  @FXML
  def initialize(): Unit = {
    Session.currentUserEmail.foreach { email =>
      DB readOnly { implicit session =>
        User.findByEmail(email).foreach { user =>
          fullNameField.setText(user.fullName)
          phoneNumberField.setText(user.phoneNumber.getOrElse(""))
          emailField.setText(user.email)
        }
      }
    }
  }


  @FXML
  def handleUpdate(): Unit = {
    val fullName = fullNameField.getText.trim
    val phone = Option(phoneNumberField.getText.trim).filter(_.nonEmpty)
    val email = emailField.getText.trim
    val newPassword = passwordField.getText.trim

    if (fullName.isEmpty) {
      showAlert(Alert.AlertType.ERROR, "Validation Error", "Full name cannot be empty.")
      return
    }

    Session.currentUserEmail.foreach { _ =>
      DB localTx { implicit session =>
        User.findByEmail(email).foreach { user =>
          val updatedUser = if (newPassword.nonEmpty) {
            user.copy(fullName = fullName, phoneNumber = phone, password = newPassword)
          } else {
            user.copy(fullName = fullName, phoneNumber = phone)
          }

          User.updateUser(updatedUser)
          showAlert(Alert.AlertType.INFORMATION, "Success", "Profile updated successfully.")
          passwordField.clear()
        }
      }
    }
  }

  private def showAlert(alertType: Alert.AlertType, title: String, message: String): Unit = {
    val alert = new Alert(alertType)
    alert.setTitle(title)
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }
}
