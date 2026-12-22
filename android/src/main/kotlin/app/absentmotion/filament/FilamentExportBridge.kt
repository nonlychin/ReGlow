package app.absentmotion.filament

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class FilamentExportBridge private constructor(
    private val engine: FilamentEngine,
    private val width: Int,
    private val height: Int
) : AutoCloseable {

    private var frameCallback: ((ByteArray) -> Unit)? = null

    private constructor(engine: FilamentEngine, size: android.util.Size) :
        this(engine, size.width, size.height) {}

    companion object {
        @JvmStatic
        fun create(engine: FilamentEngine, size: android.util.Size): FilamentExportBridge {
            return FilamentExportBridge(engine, size)
        }
    }

    fun startFrameCapture(onFrame: (ByteArray) -> Unit) {
        frameCallback = onFrame
    }

    fun stopFrameCapture() {
        frameCallback = null
    }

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
    }
}
