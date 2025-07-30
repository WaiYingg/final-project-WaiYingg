package waiying.view

import javafx.fxml.FXML
import javafx.fxml.Initializable
import javafx.scene.control.{Button, DatePicker, Label, Spinner, TextArea, TextField}
import javafx.scene.layout.{HBox, VBox}
import javafx.scene.input.MouseEvent
import javafx.stage.FileChooser

import java.net.URL
import java.time.LocalDate
import java.util.ResourceBundle
import scala.collection.mutable.ListBuffer

// ScalaFX imports for reactive properties and implicit conversions
import scalafx.Includes._
import scalafx.beans.property.{ObjectProperty, StringProperty}
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import scalafx.stage.FileChooser.ExtensionFilter // Ensure this is scalafx.stage.FileChooser.ExtensionFilter

// Explicitly import JavaFX SpinnerValueFactory for clarity and to resolve ambiguity
import javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory

import waiying.model.Crop

/**
 * Controller for the main application screen, managing crop management features.
 * Implements dynamic form updates for adding and editing crop details.
 */
class CropManagementController extends Initializable {

  // --- FXML Injected UI Elements ---

  // Form Fields
  @FXML private var formTitleLabel: Label = _
  @FXML private var cropNameField: TextField = _
  @FXML private var plantingDateField: DatePicker = _
  @FXML private var harvestDateField: DatePicker = _
  @FXML private var wateringFreqSpinner: Spinner[Integer] = _
  @FXML private var fertilizerInfoArea: TextArea = _
  @FXML private var imagePathField: TextField = _
  @FXML private var browseImageButton: Button = _

  // Form Action Buttons
  @FXML private var saveButton: Button = _
  @FXML private var cancelButton: Button = _

  // Left Panel Buttons
  @FXML private var addNewCropButton: Button = _
  @FXML private var editCropButton: Button = _
  @FXML private var deleteCropButton: Button = _

  // Right Panel - Crop Status Overview
  @FXML private var cropStatusListVBox: VBox = _

  // Center Panel - Selected Crop Details Display
  @FXML private var selectedCropDetailsVBox: VBox = _
  @FXML private var detailNameLabel: Label = _
  @FXML private var detailStatusLabel: Label = _
  @FXML private var detailNextWateringLabel: Label = _

  // --- Internal State ---

  // Simulated in-memory database of crops
  private val allCrops: ObservableBuffer[Crop] = ObservableBuffer(
    Crop("c1", "Lettuce", LocalDate.of(2024, 5, 1), LocalDate.of(2024, 7, 1), 2, "Standard organic fertilizer", None, "Healthy"),
    Crop("c2", "Tomato", LocalDate.of(2024, 4, 15), LocalDate.of(2024, 8, 1), 3, "High potassium fertilizer", None, "Needs Water"),
    Crop("c3", "Spinach", LocalDate.of(2024, 6, 10), LocalDate.of(2024, 7, 15), 1, "Nitrogen rich compost", None, "Overdue")
  )

  // Reactive property to hold the currently selected crop for editing
  private val currentEditingCrop: ObjectProperty[Option[Crop]] = ObjectProperty(None)

  // --- Initialization ---

  override def initialize(location: URL, resources: ResourceBundle): Unit = {
    println("CropManagementController initialized.")

    // Initialize spinner value factory
    // Fix 1: Use the fully qualified JavaFX class for IntegerSpinnerValueFactory
    val valueFactory = new IntegerSpinnerValueFactory(1, 30, 7)
    wateringFreqSpinner.setValueFactory(valueFactory)

    // Listen for changes in currentEditingCrop to update UI state
    currentEditingCrop.onChange { (_, _, newValue) =>
      updateFormFields(newValue)
      editCropButton.disable = newValue.isEmpty
      deleteCropButton.disable = newValue.isEmpty
    }

    // Initial UI setup
    clearForm()
    refreshCropStatusList()
    updateSelectedCropDetails(None)
  }

  // --- UI Update Methods ---

  /**
   * Populates the form fields with data from a given Crop, or clears them if None.
   * @param cropOption An Option containing the Crop to display, or None to clear.
   */
  private def updateFormFields(cropOption: Option[Crop]): Unit = {
    cropOption match {
      case Some(crop) =>
        formTitleLabel.setText(s"Edit Crop Entry: ${crop.name}")
        cropNameField.setText(crop.name)
        plantingDateField.setValue(crop.plantingDate)
        harvestDateField.setValue(crop.harvestDate)
        wateringFreqSpinner.getValueFactory.setValue(crop.wateringFrequencyDays)
        fertilizerInfoArea.setText(crop.fertilizerInfo)
        imagePathField.setText(crop.imageUrl.getOrElse(""))
        updateSelectedCropDetails(Some(crop))
      case None =>
        formTitleLabel.setText("Add New Crop Entry")
        cropNameField.clear()
        plantingDateField.setValue(null)
        harvestDateField.setValue(null)
        wateringFreqSpinner.getValueFactory.setValue(7)
        fertilizerInfoArea.clear()
        imagePathField.clear()
        updateSelectedCropDetails(None)
    }
  }

  /**
   * Clears all form fields and resets to "Add New Crop" mode.
   */
  private def clearForm(): Unit = {
    currentEditingCrop.value = None
  }

  /**
   * Refreshes the list of crops in the right panel (Crop Status Overview).
   * Makes each crop status clickable to load details.
   */
  private def refreshCropStatusList(): Unit = {
    cropStatusListVBox.getChildren.clear()

    allCrops.foreach { crop =>
      val statusEmoji = crop.status match {
        case "Healthy" => "🟢"
        case "Needs Water" => "🟠"
        case "Overdue" => "🔴"
        case _ => "⚪"
      }
      val cropLabel = new Label(s"${crop.name} ${statusEmoji} ${crop.status}")
      cropLabel.getStyleClass.add("crop-status-label")

      cropLabel.setUserData(crop.id)

      cropLabel.onMouseClicked = (event: MouseEvent) => {
        val clickedId = cropLabel.getUserData.asInstanceOf[String]
        allCrops.find(_.id == clickedId).foreach { selected =>
          currentEditingCrop.value = Some(selected)
        }
      }
      cropStatusListVBox.getChildren.add(cropLabel)
    }
  }

  /**
   * Updates the "Selected Crop Details" section below the form.
   * @param cropOption An Option containing the Crop to display, or None to clear.
   */
  private def updateSelectedCropDetails(cropOption: Option[Crop]): Unit = {
    cropOption match {
      case Some(crop) =>
        detailNameLabel.setText(s"Name: ${crop.name}")
        detailStatusLabel.setText(s"Status: ${crop.status match {
          case "Healthy" => "🟢 Healthy"
          case "Needs Water" => "🟠 Needs Water"
          case "Overdue" => "🔴 Overdue"
          case _ => crop.status
        }}")
        val nextWatering = crop.plantingDate.plusDays(crop.wateringFrequencyDays.toLong)
        detailNextWateringLabel.setText(s"Next Watering: ${nextWatering.toString} (in ${
          java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), nextWatering)
        } days)")
        selectedCropDetailsVBox.setVisible(true)
      case None =>
        detailNameLabel.setText("Name: ")
        detailStatusLabel.setText("Status: ")
        detailNextWateringLabel.setText("Next Watering: ")
        selectedCropDetailsVBox.setVisible(false)
    }
  }

  // --- Event Handlers (FXML Actions) ---

  /**
   * Handles click on "Add New Crop" button in the left panel.
   * Clears the form and prepares for a new entry.
   */
  @FXML
  private def handleAddNewCrop(): Unit = {
    clearForm()
    println("Ready to add new crop.")
  }

  /**
   * Handles click on "Edit Crop" button in the left panel.
   * Loads the currently selected crop into the form.
   */
  @FXML
  private def handleEditCrop(): Unit = {
    currentEditingCrop.value.foreach { crop =>
      println(s"Editing crop: ${crop.name}")
    }
  }

  /**
   * Handles click on "Delete Crop" button in the left panel.
   * Deletes the currently selected crop.
   */
  @FXML
  private def handleDeleteCrop(): Unit = {
    currentEditingCrop.value.foreach { cropToDelete =>
      val confirmation = new Alert(AlertType.Confirmation) {
        title = "Confirm Deletion"
        // Fix 3: Explicitly cast null to String for headerText_=. Alternatively, use "" or Option(null)
        headerText = null.asInstanceOf[String] // Or just "" if you want an empty string
        contentText = s"Are you sure you want to delete crop '${cropToDelete.name}'? This action cannot be undone."
      }.showAndWait()

      confirmation match {
        case Some(scalafx.scene.control.ButtonType.OK) =>
          allCrops -= cropToDelete
          clearForm()
          refreshCropStatusList()
          updateSelectedCropDetails(None)
          println(s"Deleted crop: ${cropToDelete.name}")
        case _ =>
          println("Deletion cancelled.")
      }
    }
  }

  /**
   * Handles the "Browse..." button click for image upload.
   * Opens a FileChooser.
   */
  @FXML
  private def handleBrowseImage(): Unit = {
    val fileChooser = new FileChooser()
    fileChooser.setTitle("Select Crop Image")
    // Fix 2: Pass extensions as a Scala Seq[String]
    fileChooser.getExtensionFilters.addAll(
      new ExtensionFilter("Image Files", Seq("*.png", "*.jpg", "*.jpeg", "*.gif")),
      new ExtensionFilter("All Files", Seq("*.*"))
    )
    val selectedFile = fileChooser.showOpenDialog(browseImageButton.getScene.getWindow)
    if (selectedFile != null) {
      imagePathField.setText(selectedFile.getAbsolutePath)
      println(s"Selected image: ${selectedFile.getAbsolutePath}")
    }
  }

  /**
   * Handles the "Save" button click.
   * Saves a new crop or updates an existing one.
   */
  @FXML
  private def handleSaveCrop(): Unit = {
    // Basic validation
    if (cropNameField.getText.isEmpty || plantingDateField.getValue == null || harvestDateField.getValue == null) {
      new Alert(AlertType.Error) {
        title = "Validation Error"
        // Fix 3: Explicitly cast null to String for headerText_=
        headerText = null.asInstanceOf[String] // Or just ""
        contentText = "Please fill in Crop Name, Planting Date, and Harvest Date."
      }.showAndWait()
      return
    }

    // Get data from form fields
    val name = cropNameField.getText
    val plantingDate = plantingDateField.getValue
    val harvestDate = harvestDateField.getValue
    val wateringFreq = wateringFreqSpinner.getValue.intValue()
    val fertilizerInfo = fertilizerInfoArea.getText
    val imageUrl = if (imagePathField.getText.nonEmpty) Some(imagePathField.getText) else None

    currentEditingCrop.value match {
      case Some(existingCrop) =>
        // Update existing crop
        val updatedCrop = existingCrop.copy(
          name = name,
          plantingDate = plantingDate,
          harvestDate = harvestDate,
          wateringFrequencyDays = wateringFreq,
          fertilizerInfo = fertilizerInfo,
          imageUrl = imageUrl
        )
        val index = allCrops.indexOf(existingCrop)
        if (index != -1) {
          allCrops.update(index, updatedCrop)
          println(s"Updated crop: ${updatedCrop.name}")
          new Alert(AlertType.Information) {
            title = "Success"
            headerText = null.asInstanceOf[String] // Fix 3
            contentText = s"Crop '${updatedCrop.name}' updated successfully!"
          }.showAndWait()
        }
      case None =>
        // Add new crop
        val newCrop = Crop(
          name = name,
          plantingDate = plantingDate,
          harvestDate = harvestDate,
          wateringFrequencyDays = wateringFreq,
          fertilizerInfo = fertilizerInfo,
          imageUrl = imageUrl
        )
        allCrops += newCrop
        println(s"Added new crop: ${newCrop.name}")
        new Alert(AlertType.Information) {
          title = "Success"
          headerText = null.asInstanceOf[String] // Fix 3
          contentText = s"New crop '${newCrop.name}' added successfully!"
        }.showAndWait()
    }

    clearForm()
    refreshCropStatusList()
  }

  /**
   * Handles the "Cancel" button click.
   * Clears the form and resets to "Add New Crop" mode.
   */
  @FXML
  private def handleCancelForm(): Unit = {
    clearForm()
    println("Form cancelled and reset.")
  }

  // --- Navigation (from NavigationLayout.fxml, if included) ---

  @FXML
  def handleDashboardClick(): Unit = {
    println("Dashboard logo clicked from CropManagementController!")
  }
}
