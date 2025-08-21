package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{ScrollPane, Label}
import javafx.scene.image.{Image, ImageView}
import javafx.scene.input.{ClipboardContent, TransferMode}
import javafx.scene.layout.{FlowPane, GridPane, StackPane, VBox}
import javafx.scene.media.{Media, MediaPlayer}
import scalafx.Includes._
import scalafx.scene.control.{Alert, ButtonType}
import scalafx.scene.control.Alert.AlertType
import waiying.model.{Crop, GardenPlot}

import java.util.UUID

case class GridSize(rows: Int, cols: Int)

class GardenLayoutController():

  @FXML private var cropScrollPane: ScrollPane = null
  @FXML private var cropList: FlowPane = null
  @FXML private var gardenGrid: GridPane = null

  private val gridSize = GridSize(rows = 4, cols = 6)
  private var plantSoundPlayer: MediaPlayer = _

  @FXML
  def initialize(): Unit =
    Crop.initializeTable()
    GardenPlot.initializeTable()
    loadCropImagesFromDB()
    refreshGardenGrid()

  private def playPlantSound(): Unit =
    try
      val resource = getClass.getResource("/audios/plant.mp3")
      if resource != null then
        val media = new Media(resource.toExternalForm)
        plantSoundPlayer = new MediaPlayer(media)
        plantSoundPlayer.setVolume(0.5)
        plantSoundPlayer.play()
      else println("Plant sound file not found.")
    catch case ex: Exception => println(s"Failed to play sound: ${ex.getMessage}")

  private def loadCropImagesFromDB(): Unit =
    cropList.getChildren.clear()
    val crops = Crop.findAll()
    for crop <- crops do
      val imageView = new ImageView()
      imageView.setFitWidth(64)
      imageView.setFitHeight(64)
      imageView.setPreserveRatio(true)
      crop.imagePath match
        case Some(path) if java.io.File(path).exists() =>
          imageView.setImage(new Image(new java.io.File(path).toURI.toString))
        case _ =>
          imageView.setImage(new Image(getClass.getResourceAsStream("/images/DefaultCrop.png")))

      imageView.setOnDragDetected { event =>
        val db = imageView.startDragAndDrop(TransferMode.COPY)
        val content = new ClipboardContent()
        content.putString(crop.name)
        db.setContent(content)
        val snapshotParams = new javafx.scene.SnapshotParameters()
        snapshotParams.setFill(javafx.scene.paint.Color.TRANSPARENT)
        val dragImage = imageView.snapshot(snapshotParams, null)
        db.setDragView(dragImage, dragImage.getWidth / 2, dragImage.getHeight / 2)
        event.consume()
      }

      val nameLabel = new Label(crop.name)
      nameLabel.getStyleClass.add("availableCropNameLabel")
      val cropBox = new VBox(5)
      cropBox.setAlignment(javafx.geometry.Pos.CENTER)
      cropBox.getChildren.addAll(imageView, nameLabel)
      cropBox.getStyleClass.add("cropBox")
      cropList.getChildren.add(cropBox)

  def refreshGardenGrid(): Unit =
    gardenGrid.getChildren.clear()
    gardenGrid.setHgap(5)
    gardenGrid.setVgap(5)
    for row <- 0 until gridSize.rows do
      for col <- 0 until gridSize.cols do
        val cell = createSoilCell(row, col)
        gardenGrid.add(cell, col, row)
    val plots = GardenPlot.findAll()
    val crops = Crop.findAll()
    for plot <- plots do
      crops.find(_.name.equalsIgnoreCase(plot.cropName)) match
        case Some(crop) =>
          val cell = getCellAt(plot.xPosition, plot.yPosition)
          placeCropImage(cell, crop, plot, saveToDB = false)
        case None =>
          println(s"Crop not found for garden plot: ${plot.cropName}")

  private def createSoilCell(row: Int, col: Int): StackPane =
    val cell = new StackPane()
    cell.setPrefSize(100, 100)
    cell.getStyleClass.add("garden-cell")

    cell.setOnDragOver { event =>
      if event.getGestureSource != cell && event.getDragboard.hasString then
        event.acceptTransferModes(TransferMode.COPY)
      event.consume()
    }

    cell.setOnDragDropped { event =>
      val db = event.getDragboard
      var success = false
      if db.hasString then
        val occupied = GardenPlot.findAll().exists(p => p.xPosition == col && p.yPosition == row)
        if occupied then
          new Alert(AlertType.Warning) {
            title = "Occupied Cell"
            headerText = None
            contentText = "This spot is already occupied!"
          }.showAndWait()
        else
          val cropName = db.getString
          Crop.findAll().find(_.name.equalsIgnoreCase(cropName)) match
            case Some(crop) =>
              val newPlot = GardenPlot(UUID.randomUUID().toString, col, row, cropName)
              newPlot.save() 
              val cellRef = getCellAt(col, row)
              placeCropImage(cellRef, crop, newPlot, saveToDB = false)
              playPlantSound()
              success = true
            case None =>
              println(s"No crop found with name: $cropName")
      event.setDropCompleted(success)
      event.consume()
    }

    cell

  private def placeCropImage(cell: StackPane, crop: Crop, plot: GardenPlot, saveToDB: Boolean): Unit =
    cell.getChildren.clear()
    val cropImage = crop.imagePath match
      case Some(path) if java.io.File(path).exists() =>
        new Image(new java.io.File(path).toURI.toString)
      case _ =>
        new Image(getClass.getResourceAsStream("/images/DefaultCrop.png"))

    val imageView = new ImageView(cropImage)
    imageView.setFitWidth(64)
    imageView.setFitHeight(64)
    imageView.setPreserveRatio(true)

    imageView.setOnMouseClicked { _ =>
      val alert = new Alert(AlertType.Confirmation) {
        title = "Confirm Deletion"
        headerText = None
        contentText = "Do you want to delete it from the grid?"
        buttonTypes = Seq(ButtonType.Yes, ButtonType.No)
      }
      val result = alert.showAndWait()
      if result.contains(ButtonType.Yes) then
        plot.delete()         
        cell.getChildren.clear() 
    }

    cell.getChildren.add(imageView)

  private def getCellAt(col: Int, row: Int): StackPane =
    gardenGrid.getChildren.toArray.collectFirst {
      case sp: StackPane if GridPane.getColumnIndex(sp) == col && GridPane.getRowIndex(sp) == row => sp
    }.getOrElse(new StackPane())
