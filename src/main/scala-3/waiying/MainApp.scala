package waiying

import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.scene.layout.{AnchorPane, VBox}
import javafx.stage.{Modality, Stage}
import waiying.model.{Crop, Diary, Task,Inventory,GardenPlot}
import waiying.view.{AboutController, CropEditController, CropManagementController, DashboardController, LoginController, TaskSchedulerController, TaskSchedulerEditController,InventoryManagementEditController}
import waiying.util.Database
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.Includes.*
import scalafx.stage.Modality.ApplicationModal
import scalafx.collections.ObservableBuffer
import scalafx.stage.StageStyle
import scalafx.scene.media.{Media, MediaPlayer}
import java.io.File

import java.net.URL


object MainApp extends JFXApp3:

  private var backgroundMusicPlayer: Option[MediaPlayer] = None
  Database.setupDB()

  var cropData: ObservableBuffer[Crop] = ObservableBuffer.empty[Crop]
  var taskData: ObservableBuffer[Task] = ObservableBuffer.empty[Task]
  var diaryData: ObservableBuffer[Diary] = ObservableBuffer.empty[Diary]
  var inventoryData: ObservableBuffer[Inventory] = ObservableBuffer.empty[Inventory]
  var gardenplotData: ObservableBuffer[GardenPlot] = ObservableBuffer.empty[GardenPlot]

  refreshCropData()
  refreshTaskData()
  refreshDiaryData()
  refreshInventoryData()
  refreshGardenPlotData()

  var rootPane: Option[javafx.scene.layout.BorderPane] = None

  override def start(): Unit =
    playBackgroundMusic()
    val rootLayoutResource: URL = getClass.getResource("/waiying/view/rootLayout.fxml")
    val loader = new FXMLLoader(rootLayoutResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()
    rootPane = Option(loader.getRoot[javafx.scene.layout.BorderPane]())
    stage = new PrimaryStage():
      title = "Ying's Urban Farming Management System"
      minWidth = 1210
      minHeight = 680
      maxWidth = 1210
      maxHeight = 680
      scene = new Scene(rootLayout)
    showLogin()

  private def playBackgroundMusic(): Unit =
    try
      val musicUrl = getClass.getResource("/audios/BackgroundMusic.mp3")
      if musicUrl == null then
        println("⚠ Background music file not found!")
      else
        val media = new Media(musicUrl.toExternalForm)
        val player = new MediaPlayer(media)
        player.setCycleCount(MediaPlayer.Indefinite)
        player.setVolume(0.05)
        player.play()
        backgroundMusicPlayer = Some(player)
        println("🎵 Background music started.")
    catch
      case e: Exception =>
        println(s"❌ Error playing background music: ${e.getMessage}")

  def refreshCropData(): Unit =
    println("🔄 Refreshing crop data from database...")
    cropData.clear()
    cropData ++= Crop.findAll()

  def refreshTaskData(): Unit =
    println("🔄 Refreshing task data from database...")
    taskData.clear()
    taskData ++= Task.findAll()

  def refreshDiaryData(): Unit =
    println("🔄 Refreshing diary data from database...")
    diaryData.clear()
    diaryData ++= Diary.findAll()

  def refreshInventoryData(): Unit =
    println("🔄 Refreshing inventory data from database...")
    inventoryData.clear()
    inventoryData++= Inventory.findAll()

  def refreshGardenPlotData(): Unit =
    println("🔄 Refreshing garden data from database...")
    gardenplotData.clear()
    gardenplotData ++= GardenPlot.findAll()

  // 🟢 Screen navigation methods
  def showLogin(): Unit =
    val login = getClass.getResource("/waiying/view/Login.fxml")
    val loader = new FXMLLoader(login)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))

  def showDashboard(): Unit =
    val dashboardResource = getClass.getResource("/waiying/view/Dashboard.fxml")
    if dashboardResource == null then
      throw new RuntimeException("Dashboard.fxml not found! Check path and build config.")

    val loader = new FXMLLoader(dashboardResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    stage.title = "Urban Farming System - Dashboard"
    println("➡️  Navigated to Dashboard")

  def showSignUp(): Unit =
    val signUpResource = getClass.getResource("/waiying/view/SignUp.fxml")
    if signUpResource == null then
      throw new RuntimeException("SignUp.fxml not found! Check path and build config.")

    val loader = new FXMLLoader(signUpResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    stage.title = "Urban Farming System - Sign Up"
    println("➡️  Navigated to Sign Up")

  def showCropManagement(): Unit =
    val cropResource = getClass.getResource("/waiying/view/CropManagement.fxml")
    if cropResource == null then
      throw new RuntimeException("CropManagement.fxml not found! Check path and build config.")

    val loader = new FXMLLoader(cropResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    stage.title = "Urban Farming System - Crop Management"
    println("➡️  Navigated to Crop Management")

  /**
   * NEW: Displays the main Task Scheduler screen.
   */
  def showTaskScheduler(): Unit = {
    val taskSchedulerResource = getClass.getResource("/waiying/view/TaskScheduler.fxml")
    if (taskSchedulerResource == null) {
      throw new RuntimeException("TaskScheduler.fxml not found! Check path and build config.")
    }
    val loader = new FXMLLoader(taskSchedulerResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    stage.title = "Urban Farming System - Task Scheduler"
    println("➡️  Navigated to Task Scheduler")
  }

  def showHealthDiary(): Unit = {
    val healthDiaryResource = getClass.getResource("/waiying/view/HealthDiary.fxml")
    if (healthDiaryResource == null) {
      throw new RuntimeException("HealthDiary.fxml not found! Check path and build config.")
    }
    val loader = new FXMLLoader(healthDiaryResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    stage.title = "Urban Farming System - Health Diary"
    println("➡️  Navigated to Health Diary")
  }

  def showInventoryManagement(): Unit =
    val inventoryResource = getClass.getResource("/waiying/view/InventoryManagement.fxml")
    if inventoryResource == null then
      throw new RuntimeException("InventoryManagement.fxml not found! Check path and build config.")

    val loader = new FXMLLoader(inventoryResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    stage.title = "Urban Farming System - Inventory Management"
    println("➡️  Navigated to Inventory Management")

  def showProfile(): Unit =
    val profileResource = getClass.getResource("/waiying/view/Profile.fxml")
    if profileResource == null then
      throw new RuntimeException("Profile.fxml not found! Check path and build config.")

    val loader = new FXMLLoader(profileResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    stage.title = "Urban Farming System - Profile"
    println("➡️  Navigated to Profile")

  def showGardenLayout(): Unit = {
    val gardenLayoutResource = getClass.getResource("/waiying/view/GardenLayout.fxml")
    if (gardenLayoutResource == null) {
      throw new RuntimeException("GardenLayout.fxml not found! Check path and build config.")
    }

    val loader = new FXMLLoader(gardenLayoutResource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    stage.title = "Urban Farming System - Garden Layout"
    println("➡️  Navigated to Garden Layout")
  }


  // 🟢 Dialogs and popups
  def showCropEdit(crop: Option[Crop]): Boolean =
    try {
      val loader = new FXMLLoader(getClass.getResource("/waiying/view/CropEdit.fxml"))
      val page = loader.load[javafx.scene.layout.AnchorPane]()

      val dialogStage = new Stage()
      // No window title since there's no border
      dialogStage.initModality(Modality.WINDOW_MODAL)
      dialogStage.initOwner(stage.delegate)

      // 🔹 Set the scene background to transparent
      val scene = new Scene(page)
      scene.setFill(javafx.scene.paint.Color.TRANSPARENT)

      // 🔹 Set the stage style to transparent to remove the window border
      dialogStage.initStyle(StageStyle.TRANSPARENT)
      dialogStage.setScene(scene.delegate)

      val controller = loader.getController[CropEditController]()
      controller.setDialogStage(dialogStage)
      crop.foreach(controller.setCrop)

      dialogStage.showAndWait()

      if (controller.isOkClicked) {
        val updatedCrop = controller.getCrop.get
        updatedCrop.save()
        refreshCropData()
        true
      } else {
        false
      }
    } catch {
      case e: Exception =>
        e.printStackTrace()
        new scalafx.scene.control.Alert(scalafx.scene.control.Alert.AlertType.Error) {
          initOwner(stage)
          title = "Error"
          headerText = "Could not load crop edit dialog"
          contentText = s"Error loading CropEdit.fxml: ${e.getMessage}"
        }.showAndWait()
        false
    }

  /**
   * Opens a dialog to add or edit a Task.
   *
   * @param taskOpt The Task to edit, or None for a new task.
   * @return true if the user clicked OK, false otherwise.
   */
  def showTaskEditDialog(taskOpt: Option[Task]): Boolean = {
    try {
      // Load the FXML and controller for the dialog
      val loader = new FXMLLoader(getClass.getResource("/waiying/view/TaskSchedulerEdit.fxml"))
      val page = loader.load().asInstanceOf[AnchorPane]
      val controller = loader.getController[waiying.view.TaskSchedulerEditController]()

      val dialogStage = new Stage()
      dialogStage.title = if (taskOpt.isEmpty) "Add New Task" else "Edit Task"
      dialogStage.initModality(Modality.WINDOW_MODAL)
      dialogStage.initOwner(stage.delegate)
      val scene = new Scene(page)
      dialogStage.setScene(scene.delegate)

      // Set the task for the controller and show the dialog
      controller.setDialogStage(dialogStage)
      controller.setTask(taskOpt)

      dialogStage.showAndWait()

      controller.getIsOkClicked // Return the result of the dialog

    } catch {
      case e: Exception => // Corrected to catch a general Exception
        e.printStackTrace()
        new scalafx.scene.control.Alert(scalafx.scene.control.Alert.AlertType.Error) {
          initOwner(stage)
          title = "Error"
          headerText = "Could not load Task dialog"
          contentText = s"Error loading TaskSchedulerEdit.fxml: ${e.getMessage}"
        }.showAndWait()
        false
    }
  }

  def showDiaryEditDialog(diaryOpt: Option[Diary]): Boolean = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/waiying/view/HealthDiaryEdit.fxml"))
      val page = loader.load[javafx.scene.layout.AnchorPane]()
      val controller = loader.getController[waiying.view.HealthDiaryEditController]()

      val dialogStage = new Stage()
      dialogStage.title = if (diaryOpt.isEmpty) "Add New Diary Entry" else "Edit Diary Entry"
      dialogStage.initModality(Modality.WINDOW_MODAL)
      dialogStage.initOwner(stage.delegate)

      val scene = new Scene(page)
      scene.setFill(javafx.scene.paint.Color.TRANSPARENT) // 🔹 Transparent background

      dialogStage.initStyle(StageStyle.TRANSPARENT) // 🔹 No window border or title bar
      dialogStage.setScene(scene)

      controller.setDialogStage(dialogStage)
      diaryOpt.foreach(controller.setDiaryEntry)

      dialogStage.showAndWait()

      controller.isSaved

    } catch {
      case e: Exception =>
        e.printStackTrace()
        new scalafx.scene.control.Alert(scalafx.scene.control.Alert.AlertType.Error) {
          initOwner(stage)
          title = "Error"
          headerText = "Could not load Diary dialog"
          contentText = s"Error loading HealthDiaryEdit.fxml: ${e.getMessage}"
        }.showAndWait()
        false
    }
  }

  def showInventoryEditDialog(inventoryOpt: Option[Inventory]): Boolean = {
    try {
      val loader = new FXMLLoader(getClass.getResource("/waiying/view/InventoryManagementEdit.fxml"))
      val page = loader.load[javafx.scene.layout.AnchorPane]()
      val controller = loader.getController[waiying.view.InventoryManagementEditController]()

      val dialogStage = new Stage()
      dialogStage.title = if (inventoryOpt.isEmpty) "Add New Inventory Item" else "Edit Inventory Item"
      dialogStage.initModality(Modality.WINDOW_MODAL)
      dialogStage.initOwner(stage.delegate)

      val scene = new Scene(page)
      scene.setFill(javafx.scene.paint.Color.TRANSPARENT)
      dialogStage.initStyle(StageStyle.TRANSPARENT)
      dialogStage.setScene(scene)

      controller.setDialogStage(dialogStage)
      inventoryOpt.foreach(controller.setInventory)

      dialogStage.showAndWait()

      controller.isSaved

    } catch {
      case e: Exception =>
        e.printStackTrace()
        new scalafx.scene.control.Alert(scalafx.scene.control.Alert.AlertType.Error) {
          initOwner(stage)
          title = "Error"
          headerText = "Could not load Inventory dialog"
          contentText = s"Error loading InventoryEdit.fxml: ${e.getMessage}"
        }.showAndWait()
        false
    }
  }

  def showAbout(): Boolean =
    val about = getClass.getResource("/waiying/view/About.fxml")
    if about == null then
      throw new RuntimeException("About.fxml not found! Check path and build config.")

    val loader = new FXMLLoader(about)
    loader.load()
    val pane = loader.getRoot[javafx.scene.control.SplitPane]()

    val mywindow = new Stage()
    mywindow.initOwner(stage)
    mywindow.initModality(ApplicationModal)
    mywindow.title = "About"
    mywindow.scene = new Scene(pane)

    val ctrl = loader.getController[AboutController]()
    ctrl.stage = Option(mywindow)
    mywindow.showAndWait()
    ctrl.okClicked
