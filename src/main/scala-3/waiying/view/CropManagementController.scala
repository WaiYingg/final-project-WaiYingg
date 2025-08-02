package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label}
import javafx.scene.layout.{HBox, VBox}
import javafx.scene.text.Text
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import waiying.MainApp
import waiying.model.Crop
import javafx.event.ActionEvent
import javafx.scene.image.{Image, ImageView}
import java.time.LocalDate
import java.io.File
import scalafx.scene.paint.Color // Import for setting text fill color

class CropManagementController:

  @FXML private var cropOverviewVBox: VBox = _
  @FXML private var cropStatusListVBox: VBox = _
  @FXML private var addNewCropButton: Button = _
  @FXML private var editCropButton: Button = _
  @FXML private var deleteCropButton: Button = _

  private var selectedCrop: Option[Crop] = None
  private var currentlyHighlightedCard: Option[VBox] = None

  def initialize(): Unit =
    refreshCropOverview()
    editCropButton.setDisable(true)
    deleteCropButton.setDisable(true)
    cropOverviewVBox.setStyle("-fx-border-color: transparent;")

    addNewCropButton.setOnAction((_) => handleAddNewCrop())
    editCropButton.setOnAction((_) => handleEditCrop())
    deleteCropButton.setOnAction((_) => handleDeleteCrop())

  /**
   * Refreshes the UI by clearing existing nodes and repopulating them
   * from the data source (now the database via MainApp.cropData).
   */
  private def refreshCropOverview(): Unit =
    cropOverviewVBox.getChildren.clear()
    cropStatusListVBox.getChildren.clear()
    selectedCrop = None
    currentlyHighlightedCard = None
    editCropButton.setDisable(true)
    deleteCropButton.setDisable(true)

    for crop <- MainApp.cropData do
      val card = new VBox()
      val unselectedStyle = "-fx-background-color: #e8f5e9; -fx-padding: 10; -fx-border-color: #c8e6c9; -fx-border-width: 1; -fx-cursor: hand; -fx-background-radius: 5; -fx-border-radius: 5;"
      val selectedStyle = "-fx-background-color: #b2dfdb; -fx-padding: 10; -fx-border-color: #00796b; -fx-border-width: 2; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0.0, 0, 0); -fx-cursor: hand; -fx-background-radius: 5; -fx-border-radius: 5;"

      card.setStyle(unselectedStyle)
      card.setSpacing(5)
      VBox.setMargin(card, new javafx.geometry.Insets(5, 0, 5, 0))

      val nameLabel = new Label(s"🌿 Name: ${crop.name}")
      nameLabel.setStyle("-fx-font-weight: bold;")
      val statusLabel = new Label(s"Status: ${crop.status}")
      val dateLabel = new Label(s"Next Watering: ${crop.nextWateringDate}")
      val fertLabel = new Label(s"Fertilizer: ${crop.fertilizerInfo}")
      val plantingDateLabel = new Label(s"Planting Date: ${crop.plantingDate.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"))}")
      val harvestDateLabel = new Label(s"Harvest Date: ${crop.harvestDate.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"))}")

      val cropImageView: ImageView = new ImageView()
      crop.imagePath.foreach { path =>
        val imageFile = new File(path)
        if (imageFile.exists()) {
          try {
            val image = new Image(imageFile.toURI.toString, 150, 0, true, true)
            cropImageView.setImage(image)
            cropImageView.setFitWidth(150)
            cropImageView.setPreserveRatio(true)
          } catch {
            case e: Exception =>
              println(s"Error loading image from $path: ${e.getMessage}")
              cropImageView.setVisible(false)
              cropImageView.setManaged(false)
          }
        } else {
          println(s"Image file not found at path: $path")
          cropImageView.setVisible(false)
          cropImageView.setManaged(false)
        }
      }

      card.getChildren.addAll(
        nameLabel,
        cropImageView,
        statusLabel,
        dateLabel,
        fertLabel,
        plantingDateLabel,
        harvestDateLabel
      )

      card.setOnMouseClicked(_ => {
        currentlyHighlightedCard.foreach { prevCard =>
          prevCard.setStyle(unselectedStyle)
        }
        card.setStyle(selectedStyle)
        currentlyHighlightedCard = Some(card)
        selectedCrop = Some(crop)
        editCropButton.setDisable(false)
        deleteCropButton.setDisable(false)
      })

      cropOverviewVBox.getChildren.add(card)

      val statusBox = new HBox()
      statusBox.setStyle("-fx-background-color: #fff3e0; -fx-padding: 5; -fx-border-color: #ffe0b2; -fx-border-width: 1;")
      val statusText = new Text(s"${crop.name}: ${crop.status}")
      // Set the color based on status
      statusText.setFill(crop.status match {
        case "Healthy" => Color.web("#4CAF50")
        case "Wilting" => Color.web("#FF9800")
        case "Harvested" => Color.web("#795548")
        case _ => Color.web("#333333") // Default color
      })
      statusBox.getChildren.add(statusText)
      cropStatusListVBox.getChildren.add(statusBox)

  // Handlers for Add, Edit, Delete buttons
  private def handleAddNewCrop(): Unit =
    val okClicked = MainApp.showCropEdit(None)
    if (okClicked) {
      refreshCropOverview()
    }

  private def handleEditCrop(): Unit =
    selectedCrop.foreach { cropToEdit =>
      val okClicked = MainApp.showCropEdit(Some(cropToEdit))
      if (okClicked) {
        refreshCropOverview()
      }
    }

  private def handleDeleteCrop(): Unit =
    selectedCrop.foreach { cropToDelete =>
      new Alert(AlertType.Confirmation) {
        initOwner(MainApp.stage)
        title = "Confirm Delete"
        headerText = s"Delete Crop: ${cropToDelete.name}?"
        contentText = "Are you sure you want to delete this crop? This action cannot be undone."
      }.showAndWait() match {
        case Some(scalafx.scene.control.ButtonType.OK) =>
          // Call the delete method on the Crop instance, which now handles database deletion.
          cropToDelete.delete()

          // Refresh the view to reflect the changes.
          refreshCropOverview()

          new Alert(AlertType.Information) {
            initOwner(MainApp.stage)
            title = "Deleted"
            headerText = None
            contentText = s"Crop '${cropToDelete.name}' has been deleted."
          }.showAndWait()
        case _ =>
        // Do nothing if cancel or closed
      }
    }
