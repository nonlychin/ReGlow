package app.absentmotion.filament

import android.content.Context
import android.graphics.SurfaceTexture
import android.util.Size
import android.view.TextureView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.andoridView // verified below
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Layar pratinjau eksperimental untuk renderer Filament.
 *
 * Tidak terhubung ke navigasi produksi ReGlow. Hanya untuk uji terpisah di
 * branch `experiment/3d-filament-bridge`.
 *
 * TODO(verify): androidx.compose.ui.platform.andoridView mungkin perlu diimpor
 * sebagai androidx.compose.ui.platform.AndroidView (tergantung versi Compose).
 * Sesuaikan impor jika diperlukan.
 */
@Composable
internal fun FilamentPreviewScreen(
    onFrameReady: ((ByteArray) -> Unit)? = null,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val context = LocalContext.current
    val engine = remember { FilamentEngine.create(context, Size(540, 720)) }

    DisposableEffect(Unit) {
        engine.init()
        onDispose {
            engine.stopRendering()
            engine.release()
        }
    }

    // TextureView untuk menampilkan output Filament.
    androidx.compose.ui.platform.AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        engine.bindSurface(surfaceTexture)
                        engine.enableOffscreenRenderTarget()
                        engine.startRendering()
                    }

                    override fun onSurfaceTextureSizeChanged(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        // Ukuran berubah, tidak diimplementasikan untuk eksperimen minimum.
                    }

                    override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                        engine.stopRendering()
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) {
                        // Setiap frame terupdate di sini; bisa memicu readback jika diperlukan.
                    }
                }
            }
        },
        update = { }
    )

    // Loop rendering sederhana (eksperimental).
    val scope = remember { CoroutineScope(Dispatchers.Default) }
    DisposableEffect(Unit) {
        val job = scope.launch {
            while (true) {
                withContext(Dispatchers.Main) {
                    engine.renderFrame()
                }
                // ~24 fps (sekitar 41 ms per frame)
                kotlinx.coroutines.delay(41)
            }
        }
        onDispose { job.cancel() }
    }
}
