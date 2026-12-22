package app.absentmotion.filament

import android.graphics.ImageFormat
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.view.Surface
import androidx.annotation.VisibleForTesting
import com.google.android.filament.SwapChain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

internal class FilamentExportBridge private constructor(
    private val engine: FilamentEngine,
    private val width: Int,
    private val height: Int
) : AutoCloseable {

    private val handlerThread = HandlerThread("FilamentExportBridge").apply { start() }
    private val handler = Handler(handlerThread.looper)

    private var imageReader: ImageReader? = null
    private var surface: Surface? = null

    private var frameCallback: ((ByteArray) -> Unit)? = null

    private constructor(engine: FilamentEngine, size: android.util.Size) :
        this(engine, size.width, size.height) {}

    companion object {
        @JvmStatic
        fun create(engine: FilamentEngine, size: android.util.Size): FilamentExportBridge {
            return FilamentExportBridge(engine, size)
        }
    }

    fun setupImageReader() {
        handler.post {
            imageReader = ImageReader.newInstance(width, height, ImageFormat.RGBA_8888, 2)
            surface = Surface(imageReader!!.surface)
            imageReader!!.setOnImageAvailableListener({ reader ->
                val image = reader.acquireLatestImage() ?: return@setOnImageAvailableListener
                val bytes = imageToRgbaByteArray(image)
                image.close()
                frameCallback?.invoke(bytes)
            }, handler)
        }
    }

    private fun imageToRgbaByteArray(image: Image): ByteArray {
        val planes = image.planes
        val buffer = planes[0].buffer
        val rowStride = planes[0].rowStride
        val pixelStride = planes[0].pixelStride
        val w = image.width
        val h = image.height

        val bytes = ByteArray(w * h * 4)
        var outIdx = 0
        for (y in 0 until h) {
            val rowStart = y * rowStride
            for (x in 0 until w) {
                val pixelIdx = rowStart + x * pixelStride
                bytes[outIdx + 0] = buffer[pixelIdx + 0]
                bytes[outIdx + 1] = buffer[pixelIdx + 1]
                bytes[outIdx + 2] = buffer[pixelIdx + 2]
                bytes[outIdx + 3] = buffer[pixelIdx + 3]
                outIdx += 4
            }
        }
        return bytes
    }

    fun startFrameCapture(onFrame: (ByteArray) -> Unit) {
        frameCallback = onFrame
    }

    fun stopFrameCapture() {
        frameCallback = null
    }

    @VisibleForTesting
    internal fun exampleExportPipelineIntegration(scope: CoroutineScope) {
        scope.launch {
            while (true) {
                val rgba = engine.readFrameRgba()
                if (rgba != null) {
                }
                delay(41)
            }
        }
    }

    override fun close() {
        stopFrameCapture()
        surface?.release()
        surface = null
        imageReader?.close()
        imageReader = null
        handlerThread.quitSafely()
    }
}
