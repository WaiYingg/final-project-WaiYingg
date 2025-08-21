package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label}
import javafx.scene.layout.{HBox, VBox}
import javafx.scene.text.Text
import scalafx.Includes.*
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import waiying.MainApp
import waiying.model.{Crop, Diary, Task, GardenPlot}
import javafx.scene.image.{Image, ImageView}
import scalafx.scene.paint.Color
import scalafx.collections.ObservableBuffer
import java.io.File

class CropManagementController:

  @FXML private var cropOverviewVBox: VBox = null
  @FXML private var cropStatusListVBox: VBox = null
  @FXML private var addNewCropButton: Button = null
  @FXML private var editCropButton: Button = null
  @FXML private var deleteCropButton: Button = null

  private var selectedCrop: Option[Crop] = None
  private var currentlyHighlightedCard: Option[VBox] = None

  def initialize(): Unit =
    refreshCropOverview()
    editCropButton.setDisable(true)
    deleteCropButton.setDisable(true)
    cropOverviewVBox.getStyleClass.add("crop-overview-box")
    addNewCropButton.setOnAction(_ => handleAddNewCrop())
    editCropButton.setOnAction(_ => handleEditCrop())
    deleteCropButton.setOnAction(_ => handleDeleteCrop())

  private def refreshCropOverview(): Unit =
    val cropsFromDB = Crop.findAll()
    MainApp.cropData = ObservableBuffer.from(
      cropsFromDB.map { crop =>
        val plots = GardenPlot.findAll().filter(_.cropName.equalsIgnoreCase(crop.name))
        plots.foreach(crop.addGardenPlot)
        crop
      }
    )
    cropOverviewVBox.getChildren.clear()
    cropStatusListVBox.getChildren.clear()
    selectedCrop = None
    currentlyHighlightedCard = None
    editCropButton.setDisable(true)
    deleteCropButton.setDisable(true)

    for crop <- MainApp.cropData do
      val card = new VBox()
      card.getStyleClass.add("crop-card")
      card.setSpacing(5)
      VBox.setMargin(card, new javafx.geometry.Insets(5, 0, 5, 0))

      val nameLabel = new Label(s"🌿 Name: ${crop.name}")
      nameLabel.getStyleClass.add("crop-name-label")

      val statusLabel = new Label(s"Status: ${crop.status}")
      statusLabel.getStyleClass.add("cropStatusText")

      val dateLabel = new Label(s"Watering Frequency: ${crop.wateringFrequencyDays} days")
      dateLabel.getStyleClass.add("crop-date-label")

      val fertLabel = new Label(s"Fertilizer: ${crop.fertilizerInfo}")
      fertLabel.getStyleClass.add("crop-fert-label")

      val plantingDateLabel = new Label(
        s"Planting Date: ${crop.plantingDate.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"))}"
      )
      plantingDateLabel.getStyleClass.add("crop-planting-label")

      val harvestDateLabel = new Label(
        s"Harvest Date: ${crop.harvestDate.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"))}"
      )
      harvestDateLabel.getStyleClass.add("crop-harvest-label")

      val cropImageView: ImageView = new ImageView()
      crop.imagePath.foreach { path =>
        val imageFile = new File(path)
        if (imageFile.exists()) then
          val image = new Image(imageFile.toURI.toString, 100, 0, true, true)
          cropImageView.setImage(image)
          cropImageView.setFitWidth(60)
          cropImageView.setPreserveRatio(true)
        else cropImageView.setVisible(false)
      }

      val plotsLabel = new Label(
        if crop.getGardenPlots.nonEmpty then
          "Plots: " + crop.getGardenPlots.map(p => s"(${p.xPosition}, ${p.yPosition})").mkString(", ")
        else "Plots: None"
      )
      plotsLabel.getStyleClass.add("crop-plots-label")
      crop.getGardenPlots.onChange { (_, _) =>
        plotsLabel.setText(
          if crop.getGardenPlots.nonEmpty then
            "Plots: " + crop.getGardenPlots.map(p => s"(${p.xPosition}, ${p.yPosition})").mkString(", ")
          else "Plots: None"
        )
      }

      card.getChildren.addAll(
        nameLabel,
        cropImageView,
        statusLabel,
        dateLabel,
        fertLabel,
        plantingDateLabel,
        harvestDateLabel,
        plotsLabel
      )

      card.setOnMouseClicked(_ => {
        currentlyHighlightedCard.foreach(_.getStyleClass.setAll("crop-card"))
        card.getStyleClass.setAll("crop-card", "crop-card-selected")
        currentlyHighlightedCard = Some(card)
        selectedCrop = Some(crop)
        editCropButton.setDisable(false)
        deleteCropButton.setDisable(false)
      })

      cropOverviewVBox.getChildren.add(card)

      val statusBox = new HBox()
      statusBox.getStyleClass.add("crop-status-box")
      val statusText = new Text(s"${crop.name}: ${crop.status}")
      statusText.getStyleClass.add("crop-status-text")
      statusText.setFill(crop.status match
        case "Healthy"    => Color.web("#4CAF50")
        case "Growing"    => Color.web("#2196F3")
        case "Flowering"  => Color.web("#E91E63")
        case "Fruiting"   => Color.web("#FFEB3B")
        case "Harvested"  => Color.web("#795548")
        case "Wilting"    => Color.web("#FF9800")
        case "Diseased"   => Color.web("#F44336")
        case _            => Color.web("#333333")
      )
      statusBox.getChildren.add(statusText)
      cropStatusListVBox.getChildren.add(statusBox)

  private def handleAddNewCrop(): Unit =
    val okClicked = MainApp.showCropEdit(None)
    if okClicked then refreshCropOverview()

  private def handleEditCrop(): Unit =
    selectedCrop.foreach { cropToEdit =>
      val okClicked = MainApp.showCropEdit(Some(cropToEdit))
      if okClicked then refreshCropOverview()
    }

  private def handleDeleteCrop(): Unit =
    selectedCrop.foreach { cropToDelete =>
      new Alert(AlertType.Confirmation) {
        initOwner(MainApp.stage)
        title = "Confirm Delete"
        headerText = s"Delete Crop: ${cropToDelete.name}?"
        contentText = "Are you sure you want to delete this crop? This action cannot be undone."
      }.showAndWait() match
        case Some(scalafx.scene.control.ButtonType.OK) =>
          try
            cropToDelete.delete()
            Diary.findAll().filter(_.cropName.equalsIgnoreCase(cropToDelete.name)).foreach(_.delete())
            Task.findAll().filter(_.plantName.equalsIgnoreCase(cropToDelete.name)).foreach(_.delete())
            GardenPlot.findAll().filter(_.cropName.equalsIgnoreCase(cropToDelete.name)).foreach(plot => GardenPlot.delete(plot.id))
            refreshCropOverview()
            new Alert(AlertType.Information) {
              initOwner(MainApp.stage)
              title = "Deleted"
              headerText = None
              contentText = s"Crop '${cropToDelete.name}', related diary entries, related tasks, and garden plots have been deleted."
            }.showAndWait()
          catch
            case ex: Exception =>
              new Alert(AlertType.Error) {
                initOwner(MainApp.stage)
                title = "Delete Failed"
                headerText = "An error occurred while deleting the crop and related data"
                contentText = ex.getMessage
              }.showAndWait()
        case _ => ()
}