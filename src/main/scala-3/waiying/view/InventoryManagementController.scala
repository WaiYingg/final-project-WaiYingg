package waiying.view

import javafx.fxml.FXML
import scalafx.scene.control.{Button, ComboBox, Label, TextField}
import scalafx.scene.layout.{GridPane, VBox}
import scalafx.collections.ObservableBuffer
import scalafx.event.ActionEvent
import scalafx.scene.image.{Image, ImageView}
import scalafx.geometry.{Insets, Pos}

import java.io.File
import waiying.MainApp
import waiying.model.Inventory

class InventoryManagementController {

  @FXML private var searchField: TextField = _
  @FXML private var categoryComboBox: ComboBox[String] = _
  @FXML private var sortComboBox: ComboBox[String] = _
  @FXML private var addNewItemButton: Button = _
  @FXML private var inventoryGrid: GridPane = _

  @FXML
  def initialize(): Unit = {
    categoryComboBox.items = ObservableBuffer(
      "All",
      "Seeds",
      "Fertilizer",
      "Pesticide",
      "Harvested Produce",
      "Tools & Equipment"
    )

    sortComboBox.items = ObservableBuffer(
      "Name (A-Z)", "Quantity (Low-High)", "Quantity (High-Low)", "Recently Added"
    )

    categoryComboBox.onAction = (_: ActionEvent) => loadInventoryItems()
    sortComboBox.onAction = (_: ActionEvent) => loadInventoryItems()
    searchField.text.onChange((_, _, _) => loadInventoryItems())
    addNewItemButton.onAction = (_: ActionEvent) => openAddInventoryWindow()

    loadInventoryItems()
  }

  private def openAddInventoryWindow(): Unit =
    if MainApp.showInventoryEditDialog(None) then
      loadInventoryItems()

  private def loadInventoryItems(): Unit = {
    inventoryGrid.children.clear()

    val allItems = Inventory.findAll()
    val searchTerm = Option(searchField.text.value).map(_.trim.toLowerCase).getOrElse("")
    val selectedCategory = categoryComboBox.value.value
    val selectedSort = sortComboBox.value.value

    var filteredItems = allItems.filter(_.name.toLowerCase.contains(searchTerm))

    if (selectedCategory != null && selectedCategory.nonEmpty && selectedCategory != "All") {
      filteredItems = filteredItems.filter(_.category.equalsIgnoreCase(selectedCategory))
    }

    selectedSort match {
      case "Name (A-Z)"             => filteredItems = filteredItems.sortBy(_.name.toLowerCase)
      case "Quantity (Low-High)"    => filteredItems = filteredItems.sortBy(_.quantity)
      case "Quantity (High-Low)"    => filteredItems = filteredItems.sortBy(_.quantity)(Ordering[Int].reverse)
      case "Recently Added"         => filteredItems = filteredItems.sortBy(_.entryDateTime)(Ordering[java.time.LocalDateTime].reverse)
      case _                        =>
    }

    var col = 0
    var row = 0
    val maxCols = 3

    for (item <- filteredItems) {
      val itemImageView = new ImageView {
        fitHeight = 100
        fitWidth = 100
        preserveRatio = true
      }
      item.imagePath.foreach { path =>
        val file = new File(path)
        if (file.exists()) {
          itemImageView.image = new Image(file.toURI.toString)
        }
      }

      val nameLabel = new Label(item.name) {
        styleClass += "inventory-management-item-name-label"
        wrapText = true
      }

      val qtyLabel = new Label(s"Quantity: ${item.quantity}") {
        styleClass += "inventory-management-item-detail-label"
      }

      val catLabel = new Label(s"Category: ${item.category}") {
        styleClass += "inventory-management-item-detail-label"
      }

      val updateButton = new Button("Update") {
        styleClass += "inventory-management-update-button"
        onAction = _ => {
          if MainApp.showInventoryEditDialog(Some(item)) then loadInventoryItems()
        }
      }

      val itemBox = new VBox(5) {
        styleClass += "inventory-management-item-card"
        prefWidth = 200
        prefHeight = 280
        alignment = Pos.TopCenter
        padding = Insets(10)
        children = Seq(itemImageView, nameLabel, qtyLabel, catLabel, updateButton)
        onMouseClicked = _ => {
          if MainApp.showInventoryEditDialog(Some(item)) then loadInventoryItems()
        }
      }

      inventoryGrid.add(itemBox, col, row)
      col += 1
      if col >= maxCols then {
        col = 0
        row += 1
      }
    }
  }
}
