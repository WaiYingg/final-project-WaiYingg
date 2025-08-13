package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, ScrollPane}
import javafx.scene.image.{Image, ImageView}
import javafx.scene.layout.{HBox, VBox, Region, Priority}
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import waiying.MainApp
import waiying.model.{Diary, Crop}

import java.time.format.DateTimeFormatter
import java.io.File

class HealthDiaryController:

  @FXML private var mainVBox: VBox = null
  @FXML private var diaryVBox: VBox = null
  @FXML private var diaryScrollPane: ScrollPane = null
  @FXML private var addButton: Button = null
  @FXML private var diaryTitleLabel: Label = null

  private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

  def initialize(): Unit =
    loadDiaryEntriesFromDB()
    addButton.setOnAction(_ => handleAddEntry())

  /**
   * Loads all entries from the database and displays them in the diaryVBox
   */
  private def loadDiaryEntriesFromDB(): Unit =
    diaryVBox.getChildren.clear()
    val diaryList = Diary.findAll().sortBy(_.dateTime)(Ordering[java.time.LocalDateTime].reverse)
    for entry <- diaryList do
      diaryVBox.getChildren.add(createDiaryEntryBox(entry))

  private def createDiaryEntryBox(entry: Diary): HBox =
    val cropImageView = new ImageView()
    cropImageView.setFitWidth(50)
    cropImageView.setFitHeight(50)
    cropImageView.getStyleClass.add("diary-crop-image")

    val cropImagePath: Option[String] =
      Crop.findAll().find(_.name.equalsIgnoreCase(entry.cropName)).flatMap(_.imagePath)

    val imageFile = cropImagePath.map(new File(_)).filter(_.exists)
    cropImageView.setImage(imageFile.map(f => new Image(f.toURI.toString)).getOrElse {
      println(s"❌ Image not found for crop: ${entry.cropName}")
      new Image(getClass.getResourceAsStream("/images/DefaultCrop.png"))
    })

    val conditionEmojiPath = entry.condition match
      case "Excellent" => "/images/ExcellentCondition.png"
      case "Good"      => "/images/GoodCondition.png"
      case "Fair"      => "/images/FairCondition.png"
      case "Poor"      => "/images/PoorCondition.png"
      case "Critical"  => "/images/CriticalCondition.png"
      case _           => ""

    val conditionImageView = new ImageView()
    conditionImageView.setFitWidth(40)
    conditionImageView.setFitHeight(40)
    conditionImageView.getStyleClass.add("diary-condition-emoji")
    val conditionStream = Option(getClass.getResourceAsStream(conditionEmojiPath))
    conditionStream match
      case Some(stream) => conditionImageView.setImage(new Image(stream))
      case None => println(s"❌ Emoji image not found: $conditionEmojiPath")

    val cropInfoBox = new VBox()
    cropInfoBox.setSpacing(5)
    cropInfoBox.getChildren.addAll(
      new Label(entry.cropName) { getStyleClass.add("diary-crop-name") },
      new Label(s"Date: ${entry.dateTime.format(dateFormatter)}") { getStyleClass.add("diary-date-label") },
      new Label(s"Tag: ${entry.tag}") { getStyleClass.add("diary-tag-label") },
      new Label(s"Note: ${entry.note}") { getStyleClass.add("diary-note-label") }
    )

    val conditionBox = new VBox()
    conditionBox.setSpacing(5)
    conditionBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT)
    conditionBox.getChildren.addAll(
      new Label(s"Condition: ${entry.condition}"),
      conditionImageView
    )

    val deleteIcon = new ImageView()
    deleteIcon.setFitWidth(29)
    deleteIcon.setFitHeight(29)
    deleteIcon.setImage(new Image(getClass.getResourceAsStream("/images/delete_icon.png")))
    deleteIcon.setOnMouseClicked(_ => handleDelete(entry))

    val deleteButtonBar = new javafx.scene.control.ButtonBar()
    deleteButtonBar.getStyleClass.add("diary-delete-buttonBar")
    deleteButtonBar.getButtons.add(deleteIcon)

    val rightSideBox = new VBox()
    rightSideBox.setSpacing(10)
    rightSideBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT)
    rightSideBox.getChildren.addAll(conditionBox, deleteButtonBar)

    val spacer = new Region()
    HBox.setHgrow(spacer, Priority.ALWAYS)

    val hbox = new HBox()
    hbox.setSpacing(10)
    hbox.setAlignment(javafx.geometry.Pos.CENTER_LEFT)
    hbox.getStyleClass.add("diary-entryHbox")
    hbox.getChildren.addAll(
      cropImageView,
      cropInfoBox,
      spacer,
      rightSideBox)
    // ✅ New: click to edit
    hbox.setOnMouseClicked { event =>
      if event.getTarget != deleteIcon then
        val okClicked = MainApp.showDiaryEditDialog(Some(entry))
        if okClicked then loadDiaryEntriesFromDB()
    }
    hbox

  /**
   * Opens the dialog to add a new diary entry, saves to DB if OK clicked
   */
  private def handleAddEntry(): Unit =
    val okClicked = MainApp.showDiaryEditDialog(None)
    if okClicked then
      loadDiaryEntriesFromDB()

  /**
   * Deletes the selected diary entry and refreshes the list
   */
  private def handleDelete(entry: Diary): Unit =
    val confirm = new Alert(AlertType.Confirmation) {
      initOwner(MainApp.stage)
      title = "Confirm Delete"
      headerText = s"Delete diary for ${entry.cropName}?"
      contentText = "This action cannot be undone."
    }.showAndWait()

    confirm match
      case Some(scalafx.scene.control.ButtonType.OK) =>
        try
          // ✅ Delete from database
          entry.delete()

          // ✅ Refresh UI
          loadDiaryEntriesFromDB()

          // ✅ Success alert
          new Alert(AlertType.Information) {
            initOwner(MainApp.stage)
            title = "Deleted"
            headerText = "Diary entry deleted"
            contentText = s"Diary for '${entry.cropName}' has been deleted successfully."
          }.showAndWait()
        catch
          case ex: Exception =>
            new Alert(AlertType.Error) {
              initOwner(MainApp.stage)
              title = "Delete Failed"
              headerText = "An error occurred while deleting the diary entry"
              contentText = ex.getMessage
            }.showAndWait()
      case _ => // Cancelled, do nothing

  /**
   * Deletes all diary entries associated with the given crop name
   */
  def deleteDiaryEntriesByCropName(cropName: String): Unit =
    try
      val entriesToDelete = Diary.findAll().filter(_.cropName.equalsIgnoreCase(cropName))
      entriesToDelete.foreach(_.delete())
    catch
      case ex: Exception =>
        new Alert(AlertType.Error) {
          initOwner(MainApp.stage)
          title = "Delete Failed"
          headerText = "An error occurred while deleting diary entries"
          contentText = ex.getMessage
        }.showAndWait()
