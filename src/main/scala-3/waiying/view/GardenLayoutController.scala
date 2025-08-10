package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{ScrollPane}
import javafx.scene.image.{Image, ImageView}
import javafx.scene.input.{ClipboardContent, TransferMode}
import javafx.scene.layout.{FlowPane, GridPane, StackPane}

import scalafx.Includes._
import scalafx.scene.control.{Alert, ButtonType}
import scalafx.scene.control.Alert.AlertType
import waiying.model.{Crop, GardenPlot}

import java.io.File
import java.util.UUID
import java.time.LocalDateTime

class GardenLayoutController():

  @FXML private var cropScrollPane: ScrollPane = null
  @FXML private var cropList: FlowPane = null
  @FXML private var gardenGrid: GridPane = null

  private val rows = 4
  private val cols = 4

  @FXML
  def initialize(): Unit =
    Crop.initializeTable()
    GardenPlot.initializeTable()
    loadCropImagesFromDB()
    setupGardenGrid()

  private def loadCropImagesFromDB(): Unit =
    cropList.getChildren.clear()
    val crops = Crop.findAll()
    for crop <- crops do
      val imageView = new ImageView()
      imageView.setFitWidth(64)
      imageView.setFitHeight(64)
      imageView.setPreserveRatio(true)

      crop.imagePath match
        case Some(path) if File(path).exists() =>
          imageView.setImage(new Image(new File(path).toURI.toString))
        case _ =>
          imageView.setImage(new Image(getClass.getResourceAsStream("/images/DefaultCrop.png")))

      imageView.setOnDragDetected { event =>
        val db = imageView.startDragAndDrop(TransferMode.COPY)
        val content = new ClipboardContent()
        content.putString(crop.name)
        db.setContent(content)
        db.setDragView(imageView.getImage)
        event.consume()
      }

      cropList.getChildren.add(imageView)

  private def setupGardenGrid(): Unit =
    gardenGrid.getChildren.clear()
    gardenGrid.setHgap(5)
    gardenGrid.setVgap(5)

    val plots = GardenPlot.findAll()

    for row <- 0 until rows do
      for col <- 0 until cols do
        val cell = createSoilCell(row, col)
        plots.find(p => p.xPosition == col && p.yPosition == row) match
          case Some(plot) =>
            placeCropImage(cell, plot.cropName, saveToDB = false, x = col, y = row)
          case None => ()
        gardenGrid.add(cell, col, row)

  private def createSoilCell(row: Int, col: Int): StackPane =
    val cell = new StackPane()
    cell.setPrefSize(100, 100)
    cell.setStyle(
      "-fx-background-image: url('/images/soil.png'); -fx-background-size: cover; -fx-border-color: #ccc;"
    )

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
          case Some(path) if File(path).exists() =>
            new Image(new File(path).toURI.toString)
          case _ =>
            new Image(getClass.getResourceAsStream("/images/DefaultCrop.png"))

        val imageView = new ImageView(cropImage)
        imageView.setFitWidth(64)
        imageView.setFitHeight(64)
        imageView.setPreserveRatio(true)

        // Deletion with confirmation and success message
        imageView.setOnMouseClicked { _ =>
          val alert = new Alert(AlertType.Confirmation) {
            title = "Confirm Deletion"
            headerText = None
            contentText = "Do you want to delete it from the grid?"
            buttonTypes = Seq(ButtonType.Yes, ButtonType.No)
          }
          val result = alert.showAndWait()
          if result.contains(ButtonType.Yes) then
            GardenPlot.findAll()
              .find(p => p.xPosition == x && p.yPosition == y)
              .foreach(_.delete())
            cell.getChildren.clear()

            // Show "Deleted successfully!" message
            new Alert(AlertType.Information) {
              title = "Deleted"
              headerText = None
              contentText = "Deleted successfully!"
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

      case None =>
        println(s"No crop found in DB with name: $cropName")
