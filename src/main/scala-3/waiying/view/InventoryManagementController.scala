package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, ComboBox, Label, TextField}
import javafx.scene.layout.{GridPane, VBox}
import javafx.collections.FXCollections
import javafx.event.ActionEvent
import waiying.model.Inventory

class InventoryManagementController {

  @FXML private var searchField: TextField = _
  @FXML private var categoryComboBox: ComboBox[String] = _
  @FXML private var sortComboBox: ComboBox[String] = _
  @FXML private var addNewItemButton: Button = _
  @FXML private var inventoryGrid: GridPane = _

  @FXML
  def initialize(): Unit = {
    // Populate the category combo box
    val categories = FXCollections.observableArrayList(
      "All Items",
      "Gardening Supplies",
      "Harvested Produce",
      "Fertilizers",
      "Seeds"
    )
    categoryComboBox.setItems(categories)

    // Populate the sort combo box
    val sortOptions = FXCollections.observableArrayList(
      "Name (A-Z)",
      "Quantity (Low-High)",
      "Quantity (High-Low)",
      "Recently Added"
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

    addNewItemButton.setOnAction((_: ActionEvent) => {
      println("[Action] Add New Item button clicked!")
    })

    // Initial load
    loadInventoryItems()
  }

  private def loadInventoryItems(): Unit = {
    inventoryGrid.getChildren.clear()

    val allItems = Inventory.findAll() // Replace with your actual DB method
    val searchTerm = searchField.getText.trim.toLowerCase
    val filteredItems = allItems.filter { item =>
      item.name.toLowerCase.contains(searchTerm)
    }

    var col = 0
    var row = 0
    val maxCols = 3 // 3 items per row

    for (item <- filteredItems) {
      val itemBox = new VBox(5)
      itemBox.getStyleClass.add("inventory-item") // You can style this in CSS

      val nameLabel = new Label(item.name)
      val qtyLabel = new Label(s"Quantity: ${item.quantity}")
      val catLabel = new Label(s"Category: ${item.category}")
      itemBox.getChildren.addAll(nameLabel, qtyLabel, catLabel)

      inventoryGrid.add(itemBox, col, row)

      col += 1
      if (col >= maxCols) {
        col = 0
        row += 1
      }
    }
  }
}
