package soko.ekibun.stitch

import android.app.Application
import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Rect
import android.view.WindowManager
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.min

class App : Application() {
  val sp by lazy { getSharedPreferences(packageName + "_preferences", Context.MODE_PRIVATE)!! }
  private val bitmapCache by lazy { BitmapCache(this) }
  private val projects by lazy { HashMap<String, Stitch.StitchProject>() }

  override fun onCreate() {
    super.onCreate()
    app = this
  }

  val dataDirPath: String by lazy {
    (getExternalFilesDir("") ?: filesDir).absolutePath + File.separator + "Project"
  }

  companion object {

    private lateinit var app: App
    val bitmapCache get() = app.bitmapCache
    var captureProject: String? = null
    val sp get() = app.sp
    val dispatcherIO = Executors.newSingleThreadExecutor().asCoroutineDispatcher()

    fun getProject(projectKey: String): Stitch.StitchProject {
      return app.projects.getOrPut(projectKey) {
        Stitch.StitchProject(projectKey)
      }
    }

    fun getProjects(): Array<File> {
      val file = File(app.dataDirPath)
      return file.listFiles { f, _ -> f.isDirectory } ?: emptyArray()
    }

    fun getProjectFile(projectKey: String): File {
      return File(app.dataDirPath + File.separator + projectKey + File.separator + ".project")
    }

    fun newProject(): String = System.currentTimeMillis().toString(16)

    fun clearProjects() {
      val file = File(app.dataDirPath)
      runBlocking(dispatcherIO) {
        file.deleteRecursively()
      }
      app.projects.clear()
    }

    fun deleteProject(projectKey: String) {
      val file = File(app.dataDirPath, projectKey)
      app.projects.remove(projectKey)
      runBlocking(dispatcherIO) {
        file.deleteRecursively()
      }
    }

    /**
     * 获取状态栏高度（像素）。
     * 优先使用 resources 中的 status_bar_height 内部资源；若不可用则使用 insets/window 方式兜底。
     */
    fun getStatusBarHeight(): Int {
      val res = app.resources
      val id = res.getIdentifier("status_bar_height", "dimen", "android")
      if (id > 0) {
        val h = res.getDimensionPixelSize(id)
        if (h > 0) return h
      }
      // 兜底：尝试用 window 的 decorView 测量（可能还没 layout，返回 0）
      try {
        val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val rect = Rect()
        @Suppress("DEPRECATION")
        wm.defaultDisplay.getRectSize(rect)
        // 无法直接从 WindowManager 获取状态栏高度，返回 0 表示未知
      } catch (_: Exception) {
      }
      // 再兜底：按 density 估算（约 24dp）
      return (24 * Resources.getSystem().displayMetrics.density).toInt()
    }

    /** 应用顶部固定标题栏高度（dp）。微信页面实测为 42dp，与滑动内容无关 */
    private const val TITLE_BAR_DP = 42f

    /**
     * 裁掉图片顶部的状态栏与固定标题栏（返回箭头 / 右上角更多按钮所在的一条）。
     * 若启用了自动裁剪设置，则返回裁剪后的 bitmap；否则返回原图。
     */
    fun cropStatusBarIfNeeded(bitmap: Bitmap): Bitmap {
      if (!sp.getBoolean("auto_crop_status_bar", true)) return bitmap
      val statusBarPx = getStatusBarHeight()
      if (statusBarPx <= 0) return bitmap
      val titleBarPx = (TITLE_BAR_DP * app.resources.displayMetrics.density).toInt()
      var cropTop = statusBarPx + titleBarPx
      // 安全钳制：最多裁掉图片高度的 1/4，避免异常参数把内容整体切掉
      cropTop = min(cropTop, bitmap.height / 4)
      if (cropTop <= 0 || cropTop >= bitmap.height - 1) return bitmap
      return Bitmap.createBitmap(bitmap, 0, cropTop, bitmap.width, bitmap.height - cropTop)
    }
  }
}