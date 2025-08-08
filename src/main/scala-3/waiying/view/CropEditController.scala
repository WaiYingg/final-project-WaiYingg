package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, ComboBox, DatePicker, Label, TextArea, TextField}
import javafx.scene.image.{Image, ImageView}
import javafx.stage.FileChooser
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.LocalDate
import scalafx.stage.Stage
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import waiying.model.Crop

class CropEditController:

  @FXML private var idField: TextField = null
  @FXML private var nameField: TextField = null
  @FXML private var statusComboBox: ComboBox[String] = null
  @FXML private var plantingDatePicker: DatePicker = null
  @FXML private var harvestDatePicker: DatePicker = null
  @FXML private var nextWateringDaysField: TextField = null
  @FXML private var fertilizerInfoArea: TextArea = null
  @FXML private var cropPreviewImageView: ImageView = null
  @FXML private var browseImageButton: Button = null

  @FXML private var saveButton: Button = null
  @FXML private var cancelButton: Button = null
  @FXML private var closeButtonImageView: ImageView = null // 🟢 Added new FXML field

  private var dialogStage: Option[Stage] = None
  private var _crop: Option[Crop] = None
  private var okClicked = false
  private var selectedImageFile: Option[File] = None
  private var originalImagePath: Option[String] = None

  def setDialogStage(dialogStage: Stage): Unit =
    this.dialogStage = Some(dialogStage)

  def setCrop(crop: Crop): Unit =
    _crop = Some(crop)
    idField.setText(crop.id)
    nameField.setText(crop.name)
    statusComboBox.getSelectionModel.select(crop.status)
    plantingDatePicker.setValue(crop.plantingDate)
    harvestDatePicker.setValue(crop.harvestDate)
    nextWateringDaysField.setText(crop.wateringFrequencyDays.toString)
    fertilizerInfoArea.setText(crop.fertilizerInfo)

    originalImagePath = crop.imagePath
    crop.imagePath.foreach { path =>
      val imageFile = new File(path)
      if (imageFile.exists()) {
        try {
          val image = new Image(imageFile.toURI.toString)
          cropPreviewImageView.setImage(image)
        } catch {
          case e: Exception =>
            println(s"Error loading existing image from $path: ${e.getMessage}")
            cropPreviewImageView.setImage(null)
        }
      } else {
        println(s"Existing image file not found: $path")
        cropPreviewImageView.setImage(null)
      }
    }
    idField.setEditable(false)

  def isOkClicked: Boolean = okClicked

  @FXML
  private def initialize(): Unit =
    statusComboBox.getItems.addAll("Healthy", "Growing", "Flowering", "Fruiting", "Harvested", "Wilting", "Diseased")
    statusComboBox.getSelectionModel.selectFirst()

    nextWateringDaysField.textProperty().addListener((_, _, newValue) => {
      if (!newValue.matches("\\d*")) {
        nextWateringDaysField.setText(newValue.replaceAll("[^\\d]", ""))
      }
    })

    if (_crop.isEmpty) {
      idField.setEditable(true)
    }

    // 🟢 Added event handler for the close button
    if (closeButtonImageView != null) {
      closeButtonImageView.onMouseClicked = _ => handleClose()
    }

  @FXML
  private def handleBrowseImage(): Unit =
    val fileChooser = new FileChooser()
    fileChooser.setTitle("Select Crop Image")
    fileChooser.getExtensionFilters.addAll(
      new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif", "*.jpeg"),
      new FileChooser.ExtensionFilter("All Files", "*.*")
    )

    val stage = dialogStage.getOrElse(throw new IllegalStateException("Dialog Stage not set in CropEditController."))
    val selectedFile = fileChooser.showOpenDialog(stage.delegate)

    if (selectedFile != null) {
      selectedImageFile = Some(selectedFile)
      val image = new Image(selectedFile.toURI.toString)
      cropPreviewImageView.setImage(image)
    }

  @FXML
  private def handleSave(): Unit =
    if (isInputValid()) {
      val tempCrop = Crop(
        idField.getText,
        nameField.getText,
        plantingDatePicker.getValue,
        nextWateringDaysField.getText.toInt,
        harvestDatePicker.getValue,
        fertilizerInfoArea.getText,
        None,
        statusComboBox.getValue
      )

      var finalImagePath: Option[String] = None

      selectedImageFile match {
        case Some(file) =>
          val imagesDir = new File("src/main/resources/images")
          if (!imagesDir.exists()) imagesDir.mkdirs()

          val destinationFile = new File(imagesDir, file.getName)
          try {
            Files.copy(file.toPath, destinationFile.toPath, StandardCopyOption.REPLACE_EXISTING)
            finalImagePath = Some(destinationFile.getAbsolutePath)
          } catch {
            case e: Exception =>
              new Alert(AlertType.Error, s"Could not save image: ${e.getMessage}").showAndWait()
              finalImagePath = None
          }
        case None =>
          finalImagePath = originalImagePath
      }

      _crop = Some(tempCrop.copy(imagePath = finalImagePath))

      okClicked = true
      dialogStage.foreach(_.close())
    }

  @FXML
  private def handleCancel(): Unit =
    okClicked = false
    dialogStage.foreach(_.close())

  // 🟢 New method to handle the close button
  private def handleClose(): Unit = {
    okClicked = false
    dialogStage.foreach(_.close())
  }

  /**
   * Validates the user input fields.
   * This method has been updated to check for duplicate IDs by querying
   * the database directly, rather than the in-memory list.
   * @return true if the input is valid, false otherwise.
   */
  private def isInputValid(): Boolean =
    var errorMessage = ""

    if (idField.getText == null || idField.getText.trim.isEmpty)
      errorMessage += "No valid ID!\n"
    if (_crop.isEmpty && idField.getText != null && !idField.getText.trim.isEmpty) {
      if (Crop.findById(idField.getText.trim).isDefined) {
        errorMessage += s"Crop ID '${idField.getText.trim}' already exists. Please use a different ID for new crops!\n"
      }
    }
    if (nameField.getText == null || nameField.getText.trim.isEmpty)
      errorMessage += "No valid name!\n"
    if (plantingDatePicker.getValue == null)
      errorMessage += "No valid planting date!\n"
    if (harvestDatePicker.getValue == null)
      errorMessage += "No valid harvest date!\n"
    if (plantingDatePicker.getValue != null && harvestDatePicker.getValue != null && harvestDatePicker.getValue.isBefore(plantingDatePicker.getValue)) {
      errorMessage += "Harvest Date cannot be before Planting Date!\n"
    }
    try {
      val days = nextWateringDaysField.getText.toInt
      if (days <= 0) {
        errorMessage += "Next Watering Days must be a positive integer!\n"
      }
    } catch {
      case e: NumberFormatException =>
        errorMessage += "No valid next watering days (must be an integer)!\n"
    }
    if (statusComboBox.getValue == null || statusComboBox.getValue.trim.isEmpty)
      errorMessage += "No valid status selected!\n"
    if (fertilizerInfoArea.getText == null || fertilizerInfoArea.getText.trim.isEmpty)
      errorMessage += "No valid fertilizer info!\n"

    if (errorMessage.isEmpty) {
      true
    } else {
      new Alert(AlertType.Error) {
        initOwner(dialogStage.map(_.delegate).orNull)
        title = "Invalid Fields"
        headerText = "Please correct invalid fields"
        contentText = errorMessage
      }.showAndWait()
      false
    }

  def getCrop: Option[Crop] = _crop