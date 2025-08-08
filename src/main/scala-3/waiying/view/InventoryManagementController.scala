package waiying.view

import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.stage.{Modality, Stage}
import javafx.scene.control.{Button, ComboBox, Label, TextField}
import javafx.scene.layout.{GridPane, VBox}
import javafx.collections.FXCollections
import javafx.event.ActionEvent
import javafx.scene.image.{Image, ImageView}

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
    // Populate combo boxes
    val categories = FXCollections.observableArrayList(
      "All",
      "Seeds",
      "Fertilizer",
      "Pesticide",
      "Harvested Produce",
      "Tools & Equipment"
    )
    categoryComboBox.setItems(categories)

    val sortOptions = FXCollections.observableArrayList(
      "Name (A-Z)", "Quantity (Low-High)", "Quantity (High-Low)", "Recently Added"
    )
    sortComboBox.setItems(sortOptions)

    categoryComboBox.setOnAction((_: ActionEvent) => {
      val selected = categoryComboBox.getValue
      println(s"[Filter] Category selected: $selected")
      loadInventoryItems()
    })

    sortComboBox.setOnAction((_: ActionEvent) => {
      val selected = sortComboBox.getValue
      println(s"[Sort] Option selected: $selected")
      loadInventoryItems()
    })

    searchField.textProperty().addListener((_, _, newValue) => {
      println(s"[Search] Input: $newValue")
      loadInventoryItems()
    })

    // ✅ Add button opens new modal
    addNewItemButton.setOnAction((_: ActionEvent) => {
      openAddInventoryWindow()
    })

    loadInventoryItems()
  }

  private def openAddInventoryWindow(): Unit = {
    val okClicked = MainApp.showInventoryEditDialog(None)
    if okClicked then
      loadInventoryItems()
  }

  private def loadInventoryItems(): Unit = {
    inventoryGrid.getChildren.clear()

    val allItems = Inventory.findAll()
    val searchTerm = searchField.getText.trim.toLowerCase
    val selectedCategory = categoryComboBox.getValue
    val selectedSort = sortComboBox.getValue

    // 1️⃣ Filter by search term
    var filteredItems = allItems.filter { item =>
      item.name.toLowerCase.contains(searchTerm)
    }

    // 2️⃣ Filter by category (if not empty or null)
    if (selectedCategory != null && selectedCategory.nonEmpty && selectedCategory != "All") {
      filteredItems = filteredItems.filter(_.category.equalsIgnoreCase(selectedCategory))
    }

    // 3️⃣ Sort items based on selected option
    selectedSort match {
      case "Name (A-Z)" =>
        filteredItems = filteredItems.sortBy(_.name.toLowerCase)
      case "Quantity (Low-High)" =>
        filteredItems = filteredItems.sortBy(_.quantity)
      case "Quantity (High-Low)" =>
        filteredItems = filteredItems.sortBy(_.quantity)(Ordering[Int].reverse)
      case "Recently Added" =>
        filteredItems = filteredItems.sortBy(_.entryDateTime)(Ordering[java.time.LocalDateTime].reverse)
      case _ => // do nothing
    }

    // 4️⃣ Populate grid
    var col = 0
    var row = 0
    val maxCols = 3

    for (item <- filteredItems) {
      val itemBox = new VBox(5)
      itemBox.getStyleClass.add("inventory-management-item-card")
      itemBox.setPrefWidth(200)
      itemBox.setPrefHeight(280)
      itemBox.setAlignment(javafx.geometry.Pos.TOP_CENTER)
      itemBox.setPadding(new javafx.geometry.Insets(10))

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
        val okClicked = MainApp.showInventoryEditDialog(Some(item))
        if okClicked then loadInventoryItems()
      })

      itemBox.setOnMouseClicked(_ => {
        val okClicked = MainApp.showInventoryEditDialog(Some(item))
        if okClicked then loadInventoryItems()
      })

      itemBox.getChildren.addAll(itemImageView, nameLabel, qtyLabel, catLabel, updateButton)

      inventoryGrid.add(itemBox, col, row)
      col += 1
      if (col >= maxCols) {
        col = 0
        row += 1
      }
    }
  }
}