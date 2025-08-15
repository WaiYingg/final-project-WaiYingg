package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, ComboBox, TextField}
import javafx.scene.image.{Image, ImageView}
import javafx.stage.{FileChooser, Stage}
import waiying.model._
import java.io.File
import java.nio.file.{Files, StandardCopyOption}
import java.time.LocalDateTime
import scalafx.Includes._
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.{Alert, ButtonBar}
import scalafx.scene.control.Alert.AlertType
import scala.util.Try

class InventoryManagementEditController:

  @FXML private var closeButton: javafx.scene.control.ButtonBar = null
  @FXML private var browseButton: Button = null
  @FXML private var nameField: TextField = null
  @FXML private var quantityField: TextField = null
  @FXML private var decreaseBtn: Button = null
  @FXML private var increaseBtn: Button = null
  @FXML private var categoryComboBox: ComboBox[String] = null
  @FXML private var saveButton: Button = null
  @FXML private var deleteButton: Button = null
  @FXML private var itemImage: ImageView = null

  private var dialogStage: Option[Stage] = None
  private var _inventory: Option[InventoryBase] = None
  private var saved: Boolean = false
  private var selectedImageFile: Option[File] = None

  def setDialogStage(stage: Stage): Unit =
    this.dialogStage = Some(stage)

  def setInventory(inv: InventoryBase): Unit =
    _inventory = Some(inv)
    nameField.setText(inv.name)
    quantityField.setText(inv.quantity.toString)
    categoryComboBox.setValue(inv.category)
    inv.imagePath.foreach { path =>
      val file = new File(path)
      if file.exists() then
        itemImage.setImage(new Image(file.toURI.toString))
    }

  def isSaved: Boolean = saved
  def getInventory: Option[InventoryBase] = _inventory

  @FXML
  private def initialize(): Unit =
    val categories = ObservableBuffer(
      InventoryCategory.Seeds.toString,
      InventoryCategory.Fertilizer.toString,
      InventoryCategory.Pesticide.toString,
      InventoryCategory.HarvestedProduce.toString,
      "Tools & Equipment"
    )
    categoryComboBox.setItems(categories.delegate)

    browseButton.setOnAction(_ => handleBrowseImage())
    increaseBtn.setOnAction(_ => adjustQuantity(1))
    decreaseBtn.setOnAction(_ => adjustQuantity(-1))
    saveButton.setOnAction(_ => handleSave())
    closeButton.setOnMouseClicked(_ => handleClose())
    deleteButton.setOnAction(_ => handleDelete())

  private def adjustQuantity(delta: Int): Unit =
    val currentQty = Try(quantityField.getText.toInt).getOrElse(0)
    val newQty = Math.max(0, currentQty + delta)
    quantityField.setText(newQty.toString)

  private def handleBrowseImage(): Unit =
    val chooser = new FileChooser()
    chooser.setTitle("Select Item Image")
    chooser.getExtensionFilters.add(
      new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
    )
    val stage = dialogStage.getOrElse(return)
    val selected = chooser.showOpenDialog(stage)
    if selected != null then
      selectedImageFile = Some(selected)
      itemImage.setImage(new Image(selected.toURI.toString))

  private def handleSave(): Unit =
    if isInputValid() then
      val finalImagePath = selectedImageFile.map { file =>
        val imagesDir = new File("src/main/resources/images")
        if !imagesDir.exists() then imagesDir.mkdirs()
        val destFile = new File(imagesDir, file.getName)
        Files.copy(file.toPath, destFile.toPath, StandardCopyOption.REPLACE_EXISTING)
        destFile.getAbsolutePath
      }

      val now = LocalDateTime.now()
      val category = InventoryCategory.fromString(categoryComboBox.getValue)

      _inventory match
        case Some(inv) =>
          val updated = createInventoryInstance(
            category = category,
            id = inv.id,
            name = nameField.getText,
            quantity = Try(quantityField.getText.toInt).getOrElse(0),
            entryDateTime = now,
            imagePath = finalImagePath.orElse(inv.imagePath)
          )
          updated.save()
          _inventory = Some(updated)

        case None =>
          val newItem = createInventoryInstance(
            category = category,
            id = None,
            name = nameField.getText,
            quantity = Try(quantityField.getText.toInt).getOrElse(0),
            entryDateTime = now,
            imagePath = finalImagePath
          )
          newItem.save()
          _inventory = Some(newItem)

      saved = true
      dialogStage.foreach(_.close())

  private def handleDelete(): Unit =
    _inventory match
      case Some(inv) =>
        val confirm = new Alert(AlertType.Confirmation) {
          initOwner(dialogStage.map(_.delegate).orNull)
          title = "Confirm Delete"
          headerText = "Are you sure you want to delete this inventory?"
          contentText = s"Item: ${inv.name}"
          buttonTypes = Seq(
            new scalafx.scene.control.ButtonType("Yes", ButtonBar.ButtonData.Yes),
            new scalafx.scene.control.ButtonType("No", ButtonBar.ButtonData.No)
          )
        }
        confirm.showAndWait() match
          case Some(bt) if bt.buttonData == ButtonBar.ButtonData.Yes =>
            inv.delete()
            new Alert(AlertType.Information) {
              initOwner(dialogStage.map(_.delegate).orNull)
              title = "Deleted"
              headerText = None
              contentText = "The inventory is deleted."
            }.showAndWait()
            saved = true
            dialogStage.foreach(_.close())
          case _ =>
      case None =>
        dialogStage.foreach(_.close())

  @FXML
  private def handleClose(): Unit =
    saved = false
    dialogStage.foreach(_.close())

  private def isInputValid(): Boolean =
    var errorMessage = ""
    if nameField.getText == null || nameField.getText.trim.isEmpty then
      errorMessage += "Please enter an item name.\n"
    if categoryComboBox.getValue == null || categoryComboBox.getValue.trim.isEmpty then
      errorMessage += "Please select a category.\n"

    if errorMessage.isEmpty then true
    else
      new Alert(AlertType.Error) {
        initOwner(dialogStage.map(_.delegate).orNull)
        title = "Invalid Fields"
        headerText = "Please correct the errors"
        contentText = errorMessage
      }.showAndWait()
      false

  private def createInventoryInstance(
                                       category: InventoryCategory,
                                       id: Option[Long],
                                       name: String,
                                       quantity: Int,
                                       entryDateTime: LocalDateTime,
                                       imagePath: Option[String]
                                     ): InventoryBase =
    category match
      case InventoryCategory.Seeds             => SeedInventory(id, name, quantity, entryDateTime, imagePath)
      case InventoryCategory.Fertilizer        => FertilizerInventory(id, name, quantity, entryDateTime, imagePath)
      case InventoryCategory.Pesticide         => PesticideInventory(id, name, quantity, entryDateTime, imagePath)
      case InventoryCategory.ToolsAndEquipment => ToolsInventory(id, name, quantity, entryDateTime, imagePath)
      case InventoryCategory.HarvestedProduce  => HarvestedProduceInventory(id, name, quantity, entryDateTime, imagePath)
