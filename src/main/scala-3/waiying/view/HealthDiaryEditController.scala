package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, ChoiceBox, ComboBox, Label, TextArea}
import javafx.scene.image.{Image, ImageView}
import javafx.stage.{FileChooser, Stage}
import waiying.model.{Crop, Diary}

import java.io.File
import java.nio.file.{Files, StandardCopyOption}
import java.time.LocalDateTime
import scalafx.Includes.*
import scalafx.scene.control.{Alert, ButtonBar}
import scalafx.scene.control.Alert.AlertType

class HealthDiaryEditController:

  @FXML private var cropNameComboBox: ComboBox[String] = null
  @FXML private var tagChoiceBox: ChoiceBox[String] = null
  @FXML private var conditionChoiceBox: ChoiceBox[String] = null
  @FXML private var noteTextArea: TextArea = null
  @FXML private var uploadedImageView: ImageView = null
  @FXML private var uploadButton: Button = null
  @FXML private var saveButton: Button = null
  @FXML private var deleteButton: Button = null
  @FXML private var closeButton: javafx.scene.control.ButtonBar = null

  private var dialogStage: Option[Stage] = None
  private var _diary: Option[Diary] = None
  private var saved: Boolean = false
  private var selectedImageFile: Option[File] = None

  def setDialogStage(stage: Stage): Unit =
    this.dialogStage = Some(stage)

  def setDiaryEntry(diary: Diary): Unit =
    _diary = Some(diary)
    cropNameComboBox.setValue(diary.cropName)
    tagChoiceBox.setValue(diary.tag)
    conditionChoiceBox.setValue(diary.condition)
    noteTextArea.setText(diary.note)
    diary.imagePath.foreach { path =>
      val file = new File(path)
      if (file.exists()) then
        val img = new Image(file.toURI.toString)
        uploadedImageView.setImage(img)
    }

  def isSaved: Boolean = saved
  def getDiary: Option[Diary] = _diary

  @FXML
  private def initialize(): Unit =

    noteTextArea.setWrapText(true)

    cropNameComboBox.getItems.addAll(waiying.MainApp.cropData.map(_.name).toSeq: _*)
    tagChoiceBox.getItems.addAll("Watering", "Fertilizer", "Harvest", "Pest", "Note")
    conditionChoiceBox.getItems.addAll("Excellent", "Good", "Fair", "Poor", "Critical")

    uploadButton.setOnAction(_ => handleUploadImage())
    saveButton.setOnAction(_ => handleSave())
    deleteButton.setOnAction(_ => handleCancel())
    closeButton.setOnMouseClicked(_ => handleClose())

  private def handleUploadImage(): Unit =
    val chooser = new FileChooser()
    chooser.setTitle("Select Image")
    chooser.getExtensionFilters.add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"))
    val stage = dialogStage.getOrElse(return)
    val selected = chooser.showOpenDialog(stage)
    if selected != null then
      selectedImageFile = Some(selected)
      uploadedImageView.setImage(new Image(selected.toURI.toString))

  private def handleSave(): Unit =
    if isInputValid() then
      val finalImagePath = selectedImageFile.map { file =>
        val imagesDir = new File("src/main/resources/images")
        if !imagesDir.exists() then imagesDir.mkdirs()
        val destFile = new File(imagesDir, file.getName)
        Files.copy(file.toPath, destFile.toPath, StandardCopyOption.REPLACE_EXISTING)
        destFile.getAbsolutePath
      }

      _diary match
        case Some(existingDiary) =>
          val updatedDiary = existingDiary.copy(
            cropName = cropNameComboBox.getValue,
            tag = tagChoiceBox.getValue,
            condition = conditionChoiceBox.getValue,
            note = noteTextArea.getText,
            dateTime = LocalDateTime.now(),
            imagePath = finalImagePath.orElse(existingDiary.imagePath)
          )
          updatedDiary.update() // Assuming Diary has an update() method
          _diary = Some(updatedDiary)

        case None =>
          val generatedId = java.util.UUID.randomUUID().toString.take(8)
          val newDiary = Diary(
            id = generatedId,
            cropName = cropNameComboBox.getValue,
            tag = tagChoiceBox.getValue,
            condition = conditionChoiceBox.getValue,
            note = noteTextArea.getText,
            dateTime = LocalDateTime.now(),
            imagePath = finalImagePath
          )
          newDiary.save()
          _diary = Some(newDiary)

      saved = true
      dialogStage.foreach(_.close())

  private def handleCancel(): Unit =
    saved = false
    dialogStage.foreach(_.close())

  @FXML
  private def handleClose(): Unit =
    dialogStage.foreach(_.close())

  private def isInputValid(): Boolean =
    var errorMessage = ""
    if cropNameComboBox.getValue == null || cropNameComboBox.getValue.trim.isEmpty then
      errorMessage += "Please select a crop name.\n"
    if tagChoiceBox.getValue == null || tagChoiceBox.getValue.trim.isEmpty then
      errorMessage += "Please select a tag.\n"
    if conditionChoiceBox.getValue == null || conditionChoiceBox.getValue.trim.isEmpty then
      errorMessage += "Please select a condition.\n"
    if noteTextArea.getText == null || noteTextArea.getText.trim.isEmpty then
      errorMessage += "Please enter a note.\n"

    if errorMessage.isEmpty then true
    else
      new Alert(AlertType.Error) {
        initOwner(dialogStage.map(_.delegate).orNull)
        title = "Invalid Fields"
        headerText = "Please correct the errors"
        contentText = errorMessage
      }.showAndWait()
      false
