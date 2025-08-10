package waiying.view

import javafx.fxml.FXML
import javafx.scene.control.{Pagination, ScrollPane}
import javafx.scene.image.{Image, ImageView}
import javafx.scene.input.{ClipboardContent, TransferMode}
import javafx.scene.layout.{FlowPane, GridPane, StackPane}
import waiying.model.{Crop, GardenPlot}

import java.io.File
import java.util.UUID
import java.time.LocalDateTime

class GardenLayoutController:

  @FXML private var pagination: Pagination = _
  @FXML private var cropScrollPane: ScrollPane = _
  @FXML private var cropList: FlowPane = _

  private val rows = 5
  private val cols = 5

  @FXML
  def initialize(): Unit =
    // Ensure tables exist
    Crop.initializeTable()
    GardenPlot.initializeTable()

    loadCropImagesFromDB()
    setupGardenPages()

  /**
   * Loads crop images from the Crop database and makes them draggable
   */
  private def loadCropImagesFromDB(): Unit =
    cropList.getChildren.clear()
    val crops = Crop.findAll()
    for crop <- crops do
      val imageView = new ImageView()
      imageView.setFitWidth(64)
      imageView.setFitHeight(64)
      imageView.setPreserveRatio(true)

      // Load crop image from DB path
      crop.imagePath match
        case Some(path) if File(path).exists() =>
          imageView.setImage(new Image(new File(path).toURI.toString))
        case _ =>
          imageView.setImage(new Image(getClass.getResourceAsStream("/images/DefaultCrop.png")))

      // Drag detection with preview
      imageView.setOnDragDetected { event =>
        val db = imageView.startDragAndDrop(TransferMode.COPY)
        val content = new ClipboardContent()
        content.putString(crop.name) // crop name to match image later
        db.setContent(content)

        // Show image while dragging
        db.setDragView(imageView.getImage)

        event.consume()
      }

      cropList.getChildren.add(imageView)

  /**
   * Creates multiple garden pages with soil background
   */
  private def setupGardenPages(): Unit =
    pagination.setPageFactory { _ =>
      createGardenGrid()
    }

  /**
   * Creates one garden grid page
   */
  private def createGardenGrid(): GridPane =
    val grid = new GridPane()
    grid.setHgap(5)
    grid.setVgap(5)

    for row <- 0 until rows do
      for col <- 0 until cols do
        val cell = createSoilCell(row, col)
        // Load saved crop if exists
        GardenPlot.findAll().find(p => p.xPosition == col && p.yPosition == row) match
          case Some(plot) =>
            placeCropImage(cell, plot.cropName, saveToDB = false) // don't re-save
          case None => ()
        grid.add(cell, col, row)

    grid

  /**
   * Creates a StackPane with soil background and drop target
   */
  private def createSoilCell(row: Int, col: Int): StackPane =
    val cell = new StackPane()
    cell.setPrefSize(100, 100)
    cell.setStyle("-fx-background-image: url('/images/soil.png'); -fx-background-size: cover; -fx-border-color: #ccc;")

    // Drag over
    cell.setOnDragOver { event =>
      if event.getGestureSource != cell && event.getDragboard.hasString then
        event.acceptTransferModes(TransferMode.COPY)
      event.consume()
    }

    // Drop
    cell.setOnDragDropped { event =>
      val db = event.getDragboard
      var success = false
      if db.hasString then
        val cropName = db.getString
        placeCropImage(cell, cropName, saveToDB = true, x = col, y = row)
        success = true
      event.setDropCompleted(success)
      event.consume()
    }

    cell

  /**
   * Places crop image from DB into the center of a soil cell
   */
  private def placeCropImage(
                              cell: StackPane,
                              cropName: String,
                              saveToDB: Boolean,
                              x: Int = -1,
                              y: Int = -1
                            ): Unit =
    cell.getChildren.clear() // remove old crop if any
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

        cell.getChildren.add(imageView)

        // Save to DB if requested
        if saveToDB && x >= 0 && y >= 0 then
          GardenPlot(
            id = UUID.randomUUID().toString,
            xPosition = x,
            yPosition = y,
            cropName = cropName,
            plantedAt = LocalDateTime.now()
          ).save()

      case None =>
        println(s"❌ No crop found in DB with name: $cropName")
