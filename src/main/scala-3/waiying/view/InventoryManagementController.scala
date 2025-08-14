package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, ComboBox, Label, TextField}
import javafx.scene.layout.{GridPane, VBox}
import javafx.scene.image.{Image, ImageView}
import java.io.File
import waiying.MainApp
import waiying.model.Inventory
import scalafx.collections.ObservableBuffer
import scalafx.geometry.{Insets, Pos}

class InventoryManagementController {

  @FXML
  private var searchField: TextField = null
  @FXML
  private var categoryComboBox: ComboBox[String] = null
  @FXML
  private var sortComboBox: ComboBox[String] = null
  @FXML
  private var addNewItemButton: Button = null
  @FXML
  private var inventoryGrid: GridPane = null

  @FXML
  def initialize(): Unit = {
    categoryComboBox.setItems(
      ObservableBuffer(
        "All",
        "Seeds",
        "Fertilizer",
        "Pesticide",
        "Harvested Produce",
        "Tools & Equipment"
      ).delegate
    )

    sortComboBox.setItems(
      ObservableBuffer(
        "Name (A-Z)",
        "Quantity (Low-High)",
        "Quantity (High-Low)",
        "Recently Added"
      ).delegate
    )

    categoryComboBox.setOnAction(_ => loadInventoryItems())
    sortComboBox.setOnAction(_ => loadInventoryItems())
    searchField.textProperty.addListener((_, _, _) => loadInventoryItems())
    addNewItemButton.setOnAction(_ => openAddInventoryWindow())

    loadInventoryItems()
  }

  private def openAddInventoryWindow(): Unit = {
    if (MainApp.showInventoryEditDialog(None)) loadInventoryItems()
  }

  private def loadInventoryItems(): Unit = {
    inventoryGrid.getChildren.clear()

    val allItems = Inventory.findAll()
    val searchTerm = Option(searchField.getText).map(_.trim.toLowerCase).getOrElse("")
    val selectedCategory = categoryComboBox.getValue
    val selectedSort = sortComboBox.getValue

    var filteredItems = allItems.filter(_.name.toLowerCase.contains(searchTerm))

    if (selectedCategory != null && selectedCategory.nonEmpty && selectedCategory != "All") {
      filteredItems = filteredItems.filter(_.category.equalsIgnoreCase(selectedCategory))
    }

    selectedSort match {
      case "Name (A-Z)"          => filteredItems = filteredItems.sortBy(_.name.toLowerCase)
      case "Quantity (Low-High)" => filteredItems = filteredItems.sortBy(_.quantity)
      case "Quantity (High-Low)" => filteredItems = filteredItems.sortBy(_.quantity)(Ordering[Int].reverse)
      case "Recently Added"      => filteredItems = filteredItems.sortBy(_.entryDateTime)(Ordering[java.time.LocalDateTime].reverse)
      case _                     =>
    }

    var col = 0
    var row = 0
    val maxCols = 3

    for (item <- filteredItems) {
      val itemImageView = new ImageView()
      itemImageView.setFitHeight(100)
      itemImageView.setFitWidth(100)
      itemImageView.setPreserveRatio(true)

      item.imagePath.foreach { path =>
        val file = new File(path)
        if (file.exists()) {
          itemImageView.setImage(new Image(file.toURI.toString))
        }
      }

      val nameLabel = new Label(item.name)
      nameLabel.getStyleClass.add("inventory-management-item-name-label")
      nameLabel.setWrapText(true)

      val qtyLabel = new Label(s"Quantity: ${item.quantity}")
      qtyLabel.getStyleClass.add("inventory-management-item-detail-label")

      val catLabel = new Label(s"Category: ${item.category}")
      catLabel.getStyleClass.add("inventory-management-item-detail-label")

      val updateButton = new Button("Update")
      updateButton.getStyleClass.add("inventory-management-update-button")
      updateButton.setOnAction(_ => {
        if (MainApp.showInventoryEditDialog(Some(item))) loadInventoryItems()
      })

      val itemBox = new VBox(5)
      itemBox.getStyleClass.add("inventory-management-item-card")
      itemBox.setPrefWidth(200)
      itemBox.setPrefHeight(280)
      itemBox.setAlignment(Pos.TopCenter)
      itemBox.setPadding(Insets(10))
      itemBox.getChildren.addAll(itemImageView, nameLabel, qtyLabel, catLabel, updateButton)
      itemBox.setOnMouseClicked(_ => {
        if (MainApp.showInventoryEditDialog(Some(item))) loadInventoryItems()
      })

      inventoryGrid.add(itemBox, col, row)
      col += 1
      if (col >= maxCols) {
        col = 0
        row += 1
      }
    }
  }
}
