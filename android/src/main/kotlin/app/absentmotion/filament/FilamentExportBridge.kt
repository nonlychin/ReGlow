package app.absentmotion.filament

import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.view.Surface
import androidx.annotation.VisibleForTesting
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Jembatan konsep: mentransfer frame render Filament ke pipeline eksport
 * ReGlow yang sudah ada (EngineThread.exportSession { still(...) }).
 *
 * Kelas ini TIDAK mengubah kode produksi ReGlow. Hanya menunjukkan bagaimana
 * buffer RGBA dari Filament dapat disisipkan ke Exporter.kt / VideoExport.kt
 * / GifEstimate.kt tanpa sentuh kode produksi.
 *
 * TODO(verify): Implementasi sebenarnya tergantung pada:
 * 1. Apakah Filament Java API mendukung readPixels dari RenderTarget.
 * 2. Jika tidak, perlu wrapper C++ JNI minimal untuk readback texel.
 * 3. Atau render langsung ke SurfaceTexture dan tangkap melalui ImageReader.
 */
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

    @JvmStatic
    fun create(engine: FilamentEngine, size: android.util.Size): FilamentExportBridge {
        return FilamentExportBridge(engine, size)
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
        val width = image.width
        val height = image.height

        val bytes = ByteArray(width * height * 4)
        var outIdx = 0
        for (y in 0 until height) {
            val rowStart = y * rowStride
            for (x in 0 until width) {
                val pixelIdx = rowStart + x * pixelStride
                bytes[outIdx + 0] = buffer[pixelIdx + 0] // R
                bytes[outIdx + 1] = buffer[pixelIdx + 1] // G
                bytes[outIdx + 2] = buffer[pixelIdx + 2] // B
                bytes[outIdx + 3] = buffer[pixelIdx + 3] // A
                outIdx += 4
            }
        }
        return bytes
    }

    /**
     * Mulai membaca frame dari ImageReader dan mengirimkan ke callback.
     * Hasilnya dapat diteruskan ke EngineThread.exportSession { still(...) }.
     */
    fun startFrameCapture(onFrame: (ByteArray) -> Unit) {
        frameCallback = onFrame
    }

    fun stopFrameCapture() {
        frameCallback = null
    }

    /**
     * Contoh penggunaan: setiap frame yang diterima dikirim ke Exporter.
     * Kode ini hanya ilustrasi, tidak memanggil kode produksi ReGlow langsung.
     *
     * Susunan konseptual:
     *   engine.readFrameRgba() -> bytes
     *   Exporter.kt / VideoExport.kt -> video/GIF/sequence
     */
    @VisibleForTesting
    internal fun exampleExportPipelineIntegration(scope: CoroutineScope) {
        scope.launch {
            while (true) {
                val rgba = engine.readFrameRgba()
                if (rgba != null) {
                    // TODO: kirim rgba ke EngineThread.exportSession { still(...) }
                    // tanpa mengubah kode produksi.
                }
                kotlinx.coroutines.delay(41) // ~24 fps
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

    override fun finalize() {
        try { close() } finally { super.finalize() }
    }
}
