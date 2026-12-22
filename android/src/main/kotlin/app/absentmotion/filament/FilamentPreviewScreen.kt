package app.absentmotion.filament

import android.content.Context
import android.graphics.SurfaceTexture
import android.util.Size
import android.view.TextureView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.AndroidView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

@Composable
internal fun FilamentPreviewScreen(
    onFrameReady: ((ByteArray) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val engine = remember { FilamentEngine().create(context, Size(540, 720)) }

    DisposableEffect(Unit) {
        engine.init()
        onDispose {
            engine.stopRendering()
            engine.release()
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        engine.createSwapChain(surfaceTexture)
                        engine.enableOffscreenRenderTarget()
                        engine.startRendering()
                    }

                    override fun onSurfaceTextureSizeChanged(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                    }

                    override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                        engine.stopRendering()
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) {
                    }
                }
            }
        },
        update = { }
    )

    val scope = remember { CoroutineScope(Dispatchers.Default) }
    DisposableEffect(Unit) {
        val job = scope.launch {
            while (true) {
                withContext(Dispatchers.Main) {
                    engine.renderFrame()
                }
                delay(41)
            }
        }
        onDispose { job.cancel() }
    }
}
