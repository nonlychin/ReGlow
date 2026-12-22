# Eksperimen Renderer 3D: Filament (branch `experiment/3d-filament-bridge`)

## Tujuan
Uji integrasi **Filament (Google)** sebagai renderer 3D terpisah untuk ReGlow Android native, tanpa mengubah renderer Skia yang sudah berjalan dan tanpa menempelkan kode eksperimen ke `main`.

Target akhir: ReGlow mampu menghasilkan series 3D bergaya anime 2D, outputnya masuk ke pipeline eksport yang sudah ada (video/GIF/image sequence via `Exporter.kt`, `VideoExport.kt`, `GifEstimate.kt`).

## Kondisi eksperimen
- **Tidak mengubah kode produksi.** Semua file baru berada di paket `app.absentmotion.filament` dan tidak dipanggil dari `MainActivity` atau navigasi produksi.
- **Tidak mengganti renderer lama.** Skia tetap menjadi renderer utama ReGlow.
- **Babylon Native dan Zephyr3D dikecualikan** dari eksperimen ini (lihat analisis sebelumnya).
- Branch: `experiment/3d-filament-bridge` (tidak ada di `main`).

## File baru
| File | Peran |
|------|-------|
| `android/src/main/kotlin/app/absentmotion/filament/FilamentEngine.kt` | Inisialisasi Engine, Renderer, View, Scene, Camera, Surface, RenderTarget, dan readback placeholder. |
| `android/src/main/kotlin/app/absentmotion/filament/FilamentPreviewScreen.kt` | Layar Compose dengan `TextureView` untuk menampilkan output Filament (eksperimental, tidak terhubung ke produksi). |
| `android/src/main/kotlin/app/absentmotion/filament/FilamentExportBridge.kt` | Jembatan konsep mentransfer frame RGBA dari Filament ke pipeline eksport ReGlow tanpa mengubah kode produksi. |
| `android/build.gradle.kts` | Tambahan dependensi `com.google.android.filament:filament-android:1.44.0` (hanya implementation, tidak dipaksa ke produksi). |

## Dependensi yang ditambahkan
```kotlin
implementation("com.google.android.filament:filament-android:1.44.0")
```

Repositori Maven Central dan Google sudah terdaftar di `settings.gradle.kts`, sehingga Gradle bisa mencoba men-resolve.

## Hal yang perlu diverifikasi (TODO)
Tandai `// TODO(verify)` di seluruh kode Kotlin di atas. Berikut daftarnya:

1. **Versi AAR Filament** — `1.44.0` adalah estimasi. Cek Maven Central (`com.google.android.filament:filament-android`) untuk versi terbaru yang kompatibel NDK r30 / compileSdk 37.
2. **API Camera** — `cam.setProjection(...)`, `cam.lookAt(...)`, `Camera.Fov.VERTICAL` perlu disesuaikan dengan versi AAR yang sebenarnya.
3. **API View / Renderer** — `View.Builder().build(engine)`, `Renderer.Builder().build(engine)`, `view.setSurface(...)`, `view.setRenderTarget(...)`, `r.render(view, scene)` perlu diverifikasi.
4. **RenderTarget format** — `Texture.InternalFormat.RGBA8` perlu diverifikasi.
5. **Readback framebuffer** — `readFrameRgba()` saat ini mengembalikan `null` (placeholder). Jika Filament Java tidak menyediakan `readPixels`, perlu wrapper C++ JNI minimal atau render langsung ke `SurfaceTexture` + `ImageReader`.
6. **Build** — Lingkungan lokal tidak dapat menjalankan Gradle build penuh (compileSdk 37 vs SDK maksimal android-36, unduhan AGP timeout, memori ~5,8 GB). Build nyata diserahkan ke **GitHub Actions** (`nonlychin/ReGlow` sudah publik, workflow `build.yml` tersedia).

## Langkah berikutnya (jika disetujui)
1. Perbaiki impor dan method Filament sesuai dengan AAR yang tersedia (verifikasi terhadap Maven Central).
2. Buat contoh scene anime 2D-style minimum (geometri tunggal atau model glTF kecil, material toon/unlit via filamat), resolusi 540p–720p, 24 fps.
3. Uji readback frame ke ByteArray RGBA8888.
4. Masukkan buffer ke `EngineThread.exportSession { still(...) }` di branch eksperimen (tidak menyentuh `main`).
5. Profiling pada perangkat Android kelas rendah: ukuran APK, RAM GPU/CPU, frame time, throttling, verifikasi eksport video/GIF/sequence.
6. Kriteria go/no-go: build lolos dengan NDK r30 / CMake 3.31.6 / compileSdk 37, render stabil ≥24 fps, memori diterima, output lolos verifikasi eksport, build Skia utama tidak terganggu. Jika gagal → hentikan eksperimen, jangan merge ke `main`.

## Peringatan
Jangan memasang kode ini ke `main` sebelum eksperimen lolos semua kriteria di atas. Renderer 3D ini adalah tambahan, bukan penggantian pipeline ReGlow yang ada.
