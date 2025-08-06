package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, ScrollPane, ButtonType}
import javafx.scene.image.{Image, ImageView}
import javafx.scene.layout.{HBox, VBox}
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import waiying.MainApp
import waiying.model.Diary
import java.time.format.DateTimeFormatter
import java.io.File

class HealthDiaryController:

  @FXML private var mainVBox: VBox = _
  @FXML private var diaryVBox: VBox = _
  @FXML private var diaryScrollPane: ScrollPane = _
  @FXML private var addButton: Button = _
  @FXML private var diaryTitleLabel: Label = _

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

  /**
   * Creates the UI for a diary entry from a Diary database object
   */
  private def createDiaryEntryBox(entry: Diary): HBox =
    val cropImageView = new ImageView()
    cropImageView.setFitWidth(50)
    cropImageView.setFitHeight(50)
    cropImageView.getStyleClass.add("diaryCropImage")

    val imagePath = entry.imagePath.getOrElse("/images/DefaultCrop.png")
    val imageStream = Option(getClass.getResourceAsStream(imagePath))
    imageStream match
      case Some(stream) => cropImageView.setImage(new Image(stream))
      case None => println(s"❌ Image not found: $imagePath")

    val conditionEmojiPath = entry.condition match
      case "Excellent" => "/images/ExcellentCondition.png"
      case "Good"      => "/images/GoodCondition.png"
      case "Fair"      => "/images/FairCondition.png"
      case "Poor"      => "/images/PoorCondition.png"
      case "Critical"  => "/images/CriticalCondition.png"
      case _ => ""

    val conditionImageView = new ImageView()
    conditionImageView.setFitWidth(40)
    conditionImageView.setFitHeight(40)
    conditionImageView.getStyleClass.add("diaryConditionEmoji")
    val conditionStream = Option(getClass.getResourceAsStream(conditionEmojiPath))
    conditionStream match
      case Some(stream) => conditionImageView.setImage(new Image(stream))
      case None => println(s"❌ Emoji image not found: $conditionEmojiPath")

    val cropInfoBox = new VBox()
    cropInfoBox.setSpacing(5)
    cropInfoBox.getChildren.addAll(
      new Label(entry.cropName) { getStyleClass.add("diaryCropName") },
      new Label(s"Date: ${entry.dateTime.format(dateFormatter)}") { getStyleClass.add("diaryDateLabel") },
      new Label(s"Tag: ${entry.tag}") { getStyleClass.add("diaryTagLabel") },
      new Label(s"Note: ${entry.note}") { getStyleClass.add("diaryNoteLabel") }
    )

    val conditionBox = new VBox()
    conditionBox.setSpacing(5)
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
    deleteButtonBar.getStyleClass.add("diaryDeleteButtonBar")
    deleteButtonBar.getButtons.add(deleteIcon)

    val hbox = new HBox()
    hbox.setSpacing(10)
    hbox.setAlignment(javafx.geometry.Pos.CENTER_LEFT)
    hbox.getStyleClass.add("diaryEntryHbox")
    hbox.getChildren.addAll(cropImageView, cropInfoBox, conditionBox, deleteButtonBar)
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
    new Alert(AlertType.Confirmation) {
      initOwner(MainApp.stage)
      title = "Confirm Delete"
      headerText = s"Delete diary for ${entry.cropName}?"
      contentText = "This action cannot be undone."
    }.showAndWait() match
      case Some(scalafx.scene.control.ButtonType.OK) =>
        entry.delete()
        loadDiaryEntriesFromDB()
        new Alert(AlertType.Information) {
          initOwner(MainApp.stage)
          title = "Deleted"
          contentText = s"Diary entry deleted."
        }.showAndWait()
      case _ =>
