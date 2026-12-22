package app.absentmotion.filament

import android.content.Context
import android.graphics.SurfaceTexture
import android.util.Size
import android.view.Surface
import androidx.annotation.GuardedBy
import androidx.annotation.VisibleForTesting
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.IndexBuffer
import com.google.android.filament.Material
import com.google.android.filament.Renderer
import com.google.android.filament.RenderTarget
import com.google.android.filament.Scene
import com.google.android.filament.Texture
import com.google.android.filament.View
import com.google.android.filament.VertexBuffer
import com.google.android.filament.Viewport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Pengelola siklus hidup mesin Filament untuk eksperimen renderer 3D terpisah.
 *
 * Kelas ini TIDAK terhubung ke kode produksi ReGlow. Digunakan hanya untuk uji
 * terpisah di branch `experiment/3d-filament-bridge`.
 *
 * Peringatan: beberapa method API Filament Java perlu diverifikasi terhadap
 * versi AAR yang sebenarnya (com.google.android.filament:filament-android:1.44.0).
 * Jika method tidak ditemukan, sesuaikan dengan class yang tersedia di AAR.
 */
internal class FilamentEngine private constructor(
    private val context: Context,
    private val size: Size
) : AutoCloseable {

    @GuardedBy("lock")
    private var engine: Engine? = null

    @GuardedBy("lock")
    private var renderer: Renderer? = null

    @GuardedBy("lock")
    private var view: View? = null

    @GuardedBy("lock")
    private var scene: Scene? = null

    @GuardedBy("lock")
    private var camera: Camera? = null

    @GuardedBy("lock")
    private var surfaceTexture: SurfaceTexture? = null

    @GuardedBy("lock")
    private var surface: Surface? = null

    @GuardedBy("lock")
    private var renderTarget: RenderTarget? = null

    private val lock = Any()

    private var rendering = false

    private constructor(context: Context) : this(context, Size(540, 720)) {
        // Default resolusi rendah agar ramah perangkat kelas rendah.
    }

    /**
     * Buat instance [FilamentEngine] dan inisialisasi mesin Filament.
     */
    @JvmStatic
    fun create(context: Context, size: Size = Size(540, 720)): FilamentEngine {
        return FilamentEngine(context.applicationContext, size)
    }

    fun init() {
        synchronized(lock) {
            if (engine != null) return
            // TODO(verify): Engine.create() adalah API publik Filament Java.
            engine = com.google.android.filament.Filament.create()
            renderer = Renderer.Builder().build(engine!!)
            view = View.Builder().build(engine!!)
            scene = Scene.Builder().build(engine!!)
            camera = Camera.Builder().build(engine!!)
            setupCamera()
        }
    }

    private fun setupCamera() {
        val cam = camera ?: return
        // TODO(verify): Camera.Builder API perlu disesuaikan dengan versi AAR.
        cam.setProjection(0.0, 1.0, -1.0, 1.0, 0.1, 10.0, Camera.Fov.VERTICAL)
        cam.lookAt(
            0.0, 0.0, 3.0, // posisi kamera
            0.0, 0.0, 0.0, // titik dilihat
            0.0, 1.0, 0.0  // up vector
        )
        view!!.camera = cam
        view!!.scene = scene!!
    }

    /**
     * Bind TextureView/SurfaceTexture ke View agar dapat ditampilkan di UI.
     */
    fun bindSurface(surfaceTexture: SurfaceTexture) {
        synchronized(lock) {
            this.surfaceTexture = surfaceTexture
            this.surface = Surface(surfaceTexture)
            view!!.setSurface(surface!!)
            view!!.viewport = Viewport(0, 0, size.width, size.height)
        }
    }

    /**
     * Aktifkan rendering offscreen ke RenderTarget untuk readback framebuffer
     * ke pipeline eksport ReGlow (still/video/GIF/image sequence).
     */
    fun enableOffscreenRenderTarget() {
        synchronized(lock) {
            if (renderTarget != null) return
            // TODO(verify): RenderTarget.Builder API perlu diverifikasi.
            val rt = RenderTarget.Builder()
                .dimensions(size.width, size.height)
                .format(Texture.InternalFormat.RGBA8)
                .build(engine!!)
            renderTarget = rt
            view!!.setRenderTarget(rt)
        }
    }

    /**
     * Render satu frame. Dipanggil dari loop rendering.
     */
    fun renderFrame() {
        synchronized(lock) {
            if (!rendering) return
            val r = renderer ?: return
            val v = view ?: return
            val s = scene ?: return
            // TODO(verify): Renderer.render API perlu diverifikasi.
            r.render(v, s)
        }
    }

    fun startRendering() {
        synchronized(lock) { rendering = true }
    }

    fun stopRendering() {
        synchronized(lock) { rendering = false }
    }

    /**
     * Baca piksel framebuffer terbaru ke ByteArray RGBA8888 untuk masukkan
     * ke EngineThread.exportSession { still(...) } di pipeline eksport ReGlow.
     *
     * TODO(verify): Filament Java API untuk readPixels mungkin berbeda atau
     * memerlukan C++ JNI wrapper. Jika tidak tersedia di Java, buat wrapper
     * minimal di C++ atau render langsung ke SurfaceTexture tanpa readback.
     */
    suspend fun readFrameRgba(): ByteArray? = withContext(Dispatchers.Default) {
        synchronized(lock) {
            readFrameRgbaLocked()
        }
    }

    @GuardedBy("lock")
    private fun readFrameRgbaLocked(): ByteArray? {
        // Placeholder: implementasi readback sebenarnya tergantung API Filament.
        // Jika RenderTarget tersedia, baca texel dari texture render target.
        // Jika tidak, render langsung ke SurfaceTexture dan skip readback.
        return null
    }

    fun release() {
        synchronized(lock) {
            rendering = false
            surface?.release()
            surface = null
            surfaceTexture?.release()
            surfaceTexture = null
            renderTarget?.release()
            renderTarget = null
            view?.release()
            view = null
            scene?.release()
            scene = null
            camera?.release()
            camera = null
            renderer?.release()
            renderer = null
            engine?.release()
            engine = null
        }
    }

    override fun finalize() {
        try { release() } finally { super.finalize() }
    }

    companion object {
        @JvmStatic
        fun newInstance(context: Context, size: Size): FilamentEngine {
            return create(context, size)
        }
    }

    /**
     * Contoh geometri minimum: persegi panjang berwarna solid untuk uji render
     * anime 2D style. Digunakan oleh [FilamentScene].
     */
    @VisibleForTesting
    internal data class SimpleQuad(
        val vertexBuffer: VertexBuffer?,
        val indexBuffer: IndexBuffer?,
        val material: Material?,
        val renderableId: Long = 0
    )
}
