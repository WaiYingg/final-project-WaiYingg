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
import java.time.LocalDateTime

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
    setupGardenGrid()

  private def playPlantSound(): Unit =
    try
      val resource = getClass.getResource("/audios/plant.mp3")
      if resource != null then
        val media = new Media(resource.toExternalForm)
        plantSoundPlayer = new MediaPlayer(media)
        plantSoundPlayer.setVolume(0.5)
        plantSoundPlayer.play()
        println("Playing plant sound.")
      else
        println("Plant sound file not found in resources.")
    catch
      case ex: Exception =>
        println(s"Failed to play sound: ${ex.getMessage}")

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

  private def setupGardenGrid(): Unit =
    gardenGrid.getChildren.clear()
    gardenGrid.setHgap(5)
    gardenGrid.setVgap(5)

    val plots = GardenPlot.findAll()

    for row <- 0 until gridSize.rows do
      for col <- 0 until gridSize.cols do
        val cell = createSoilCell(row, col)
        plots.find(p => p.xPosition == col && p.yPosition == row) match
          case Some(plot) =>
            placeCropImage(cell, plot.cropName, saveToDB = false, x = col, y = row)
          case None => ()
        gardenGrid.add(cell, col, row)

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
        val occupied = GardenPlot.findAll().exists(p =>
          p.xPosition == col && p.yPosition == row
        )
        if occupied then
          new Alert(AlertType.Warning) {
            title = "Occupied Cell"
            headerText = None
            contentText = "This spot is already occupied!"
          }.showAndWait()
        else
          val cropName = db.getString
          placeCropImage(cell, cropName, saveToDB = true, x = col, y = row)
          success = true
      event.setDropCompleted(success)
      event.consume()
    }

    cell

  private def placeCropImage(
                              cell: StackPane,
                              cropName: String,
                              saveToDB: Boolean,
                              x: Int = -1,
                              y: Int = -1
                            ): Unit =
    cell.getChildren.clear()
    val crops = Crop.findAll()
    val cropOpt = crops.find(_.name.equalsIgnoreCase(cropName))

    cropOpt match
      case Some(crop) =>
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
            contentText = "Do you want to delete it from the grid? This will also remove all associated garden plots."
            buttonTypes = Seq(ButtonType.Yes, ButtonType.No)
          }
          val result = alert.showAndWait()
          if result.contains(ButtonType.Yes) then
            GardenPlot.findAll()
              .find(p => p.xPosition == x && p.yPosition == y)
              .foreach(_.delete())

            deleteGardenPlotsByCropName(cropName)

            cell.getChildren.clear()

            new Alert(AlertType.Information) {
              title = "Deleted"
              headerText = None
              contentText = "Deleted successfully, including all associated garden plots!"
            }.showAndWait()
        }

        cell.getChildren.add(imageView)

        if saveToDB && x >= 0 && y >= 0 then
          GardenPlot(
            id = UUID.randomUUID().toString,
            xPosition = x,
            yPosition = y,
            cropName = cropName,
            plantedAt = LocalDateTime.now()
          ).save()
          playPlantSound()

      case None =>
        println(s"No crop found in DB with name: $cropName")

  private def deleteGardenPlotsByCropName(cropName: String): Unit =
    try
      val plotsToDelete = GardenPlot.findAll().filter(_.cropName.equalsIgnoreCase(cropName))
      plotsToDelete.foreach(_.delete())
    catch
      case ex: Exception =>
        new Alert(AlertType.Error) {
          title = "Delete Failed"
          headerText = "Failed to delete garden plots associated with crop"
          contentText = ex.getMessage
        }.showAndWait()
