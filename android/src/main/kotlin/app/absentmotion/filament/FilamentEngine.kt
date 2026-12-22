package app.absentmotion.filament

import android.content.Context
import android.graphics.SurfaceTexture
import android.util.Size
import android.view.Surface
import androidx.annotation.GuardedBy
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.IndexBuffer
import com.google.android.filament.Material
import com.google.android.filament.Renderer
import com.google.android.filament.RenderTarget
import com.google.android.filament.Scene
import com.google.android.filament.SwapChain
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
 * API yang digunakan sesuai dengan com.google.android.filament:filament-android.
 * Referensi: https://github.com/google/filament/tree/main/android/filament-android
 *
 * Arsitektur render:
 *   Engine -> SwapChain (native surface), Renderer, Scene, View, Camera
 *   Loop: renderer.beginFrame(swapChain) -> renderer.render(view) -> renderer.endFrame()
 *
 * Peringatan: Versi AAR dan nama method perlu diverifikasi saat build pertama
 * di GitHub Actions. Jika ada method yang tidak ditemukan, sesuaikan dengan
 * class yang tersedia di AAR yang diunduh Gradle.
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
    private var cameraEntity: Long = 0

    @GuardedBy("lock")
    private var swapChain: SwapChain? = null

    @GuardedBy("lock")
    private var renderTarget: RenderTarget? = null

    @GuardedBy("lock")
    private var readbackTexture: Texture? = null

    private val lock = Any()

    private var rendering = false

    private constructor(context: Context) : this(context, Size(540, 720)) {
        // Default resolusi rendah agar ramah perangkat kelas rendah.
    }

    /**
     * Buat instance [FilamentEngine].
     */
    @JvmStatic
    fun create(context: Context, size: Size = Size(540, 720)): FilamentEngine {
        return FilamentEngine(context.applicationContext, size)
    }

    /**
     * Inisialisasi Engine, Renderer, Scene, View, Camera.
     * Harus dipanggil sebelum [createSwapChain].
     */
    fun init() {
        synchronized(lock) {
            if (engine != null) return
            // Engine.create() adalah entry point statis Filament Java.
            engine = Engine.create()
            renderer = engine!!.createRenderer()
            scene = engine!!.createScene()
            view = engine!!.createView()
            // Camera perlu Entity dari EntityManager.
            val entityManager = engine!!.entityManager
            cameraEntity = entityManager.create()
            camera = engine!!.createCamera(cameraEntity)
            setupCamera()
            view!!.scene = scene
            view!!.camera = camera
        }
    }

    private fun setupCamera() {
        val cam = camera ?: return
        // Proyeksi perspektif sederhana untuk uji anime 2D style.
        cam.setProjection(45.0, size.width.toFloat() / size.height.toFloat(), 0.1, 10.0)
    }

    /**
     * Buat SwapChain dari SurfaceTexture (untuk tampilan di UI via TextureView).
     * CONFIG_READABLE diaktifkan agar frame bisa di-readback ke CPU untuk pipeline eksport.
     */
    fun createSwapChain(surfaceTexture: SurfaceTexture) {
        synchronized(lock) {
            val engine = this.engine ?: return
            val surface = Surface(surfaceTexture)
            // CONFIG_READABLE = 0x2 diperlukan untuk copyFrame/readback sumber.
            swapChain = engine.createSwapChain(surface, SwapChain.CONFIG_READABLE)
            view!!.viewport = Viewport(0, 0, size.width, size.height)
        }
    }

    /**
     * Aktifkan RenderTarget offscreen untuk readback framebuffer
     * ke pipeline eksport ReGlow (still/video/GIF/image sequence).
     * Membuat Texture 2D RGBA8 dan melekatkannya ke RenderTarget COLOR0.
     */
    fun enableOffscreenRenderTarget() {
        synchronized(lock) {
            if (renderTarget != null) return
            val engine = this.engine ?: return
            // Buat Texture 2D RGBA8 untuk attachment render target.
            val tex = Texture.Builder()
                .sampler(Texture.Sampler.SAMPLER_2D)
                .width(size.width)
                .height(size.height)
                .format(Texture.InternalFormat.RGBA8)
                .build(engine)
            readbackTexture = tex
            val rt = RenderTarget.Builder()
                .texture(RenderTarget.AttachmentPoint.COLOR0, tex)
                .build(engine)
            renderTarget = rt
            view!!.setRenderTarget(rt)
        }
    }

    /**
     * Render satu frame ke SwapChain atau RenderTarget.
     * Dipanggil dari loop rendering.
     */
    fun renderFrame() {
        synchronized(lock) {
            if (!rendering) return
            val r = renderer ?: return
            val sc = swapChain ?: return
            val v = view ?: return
            // Render loop standar Filament: beginFrame -> render -> endFrame.
            if (r.beginFrame(sc)) {
                r.render(v)
                r.endFrame()
            }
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
     * TODO(verify): Filament Java API tidak langsung menyediakan readPixels dari
     * RenderTarget/Texture ke CPU. Opsi yang tersedia:
     * 1. Renderer.copyFrame() ke SwapChain lain yang readable, lalu baca via ImageReader.
     * 2. Wrapper C++ JNI minimal untuk glReadPixels dari RenderTarget FBO.
     * Jika tidak tersedia, render langsung ke SwapChain dan skip readback.
     */
    suspend fun readFrameRgba(): ByteArray? = withContext(Dispatchers.Default) {
        synchronized(lock) {
            readFrameRgbaLocked()
        }
    }

    @GuardedBy("lock")
    private fun readFrameRgbaLocked(): ByteArray? {
        // Placeholder: implementasi readback sebenarnya tergantung API Filament.
        // Saat ini mengembalikan null; gunakan SwapChain langsung untuk tampilan.
        return null
    }

    fun release() {
        synchronized(lock) {
            rendering = false
            swapChain?.let { engine?.destroy(it) }
            swapChain = null
            renderTarget?.let { engine?.destroy(it) }
            renderTarget = null
            readbackTexture?.let { engine?.destroy(it) }
            readbackTexture = null
            view?.let { engine?.destroy(it) }
            view = null
            scene?.let { engine?.destroy(it) }
            scene = null
            if (cameraEntity != 0L) {
                engine?.entityManager?.destroy(cameraEntity)
                cameraEntity = 0
            }
            camera = null
            renderer?.let { engine?.destroy(it) }
            renderer = null
            engine?.let { Engine.destroy(it) }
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
     * anime 2D style.
     */
    @Suppress("unused")
    @GuardedBy("lock")
    internal data class SimpleQuad(
        val vertexBuffer: VertexBuffer?,
        val indexBuffer: IndexBuffer?,
        val material: Material?,
        val renderableId: Long = 0
    )
}
