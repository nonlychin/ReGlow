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

internal class FilamentEngine private constructor(
    private val context: Context,
    private val size: Size
) {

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

    private constructor(context: Context) : this(context, Size(540, 720)) {}

    fun create(context: Context, size: Size = Size(540, 720)): FilamentEngine {
        return FilamentEngine(context.applicationContext, size)
    }

    fun init() {
        synchronized(lock) {
            if (engine != null) return
            engine = Engine.create()
            renderer = engine!!.createRenderer()
            scene = engine!!.createScene()
            view = engine!!.createView()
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
        cam.setProjection(45.0f, size.width.toFloat() / size.height.toFloat(), 0.1f, 10.0f)
    }

    fun createSwapChain(surfaceTexture: SurfaceTexture) {
        synchronized(lock) {
            val engine = this.engine ?: return
            val surface = Surface(surfaceTexture)
            swapChain = engine.createSwapChain(surface, SwapChain.CONFIG_READABLE)
            view!!.viewport = Viewport(0, 0, size.width, size.height)
        }
    }

    fun enableOffscreenRenderTarget() {
        synchronized(lock) {
            if (renderTarget != null) return
            val engine = this.engine ?: return
            val tex = Texture.Builder()
                .sampler(Texture.Sampler.SAMPLER_2D)
                .width(size.width)
                .height(size.height)
                .format(Texture.InternalFormat.RGBA8)
                .build(engine)
            readbackTexture = tex
            val rt = RenderTarget.Builder()
                .texture(0, tex)
                .build(engine)
            renderTarget = rt
            view!!.setRenderTarget(rt)
        }
    }

    fun renderFrame() {
        synchronized(lock) {
            if (!rendering) return
            val r = renderer ?: return
            val sc = swapChain ?: return
            val v = view ?: return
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

    suspend fun readFrameRgba(): ByteArray? = withContext(Dispatchers.Default) {
        synchronized(lock) {
            readFrameRgbaLocked()
        }
    }

    @GuardedBy("lock")
    private fun readFrameRgbaLocked(): ByteArray? {
        return null
    }

    fun release() {
        synchronized(lock) {
            rendering = false
            engine?.let { Engine.destroy(it) }
            engine = null
            renderer = null
            view = null
            scene = null
            camera = null
            swapChain = null
            renderTarget = null
            readbackTexture = null
            cameraEntity = 0
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(context: Context, size: Size): FilamentEngine {
            return create(context, size)
        }
    }

    @Suppress("unused")
    @GuardedBy("lock")
    internal data class SimpleQuad(
        val vertexBuffer: VertexBuffer?,
        val indexBuffer: IndexBuffer?,
        val material: Material?,
        val renderableId: Long = 0
    )
}
