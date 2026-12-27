# ReGlow

<p align="center">
  <img src="docs/logo.png" alt="ReGlow" width="128" height="128">
</p>

**ReGlow** is a free, open-source motion graphics, animation and video editor for Android — a rebranded fork of
[AbsentMotion](https://github.com/Comett1225/AbsentMotion) by the AbsentMotion authors, itself a free
Alight Motion / CapCut alternative. No subscription, no watermark on exports, and everything runs on your
phone, offline.

**Join the ReGlow Discord:** https://discord.gg/TpZsq9WTr

> ReGlow is modified from AbsentMotion and licensed under the Apache License 2.0 (see `LICENSE`).
> The upstream credit in `NOTICE` is kept unchanged, as the licence requires. Internal file-format
> identifiers from AbsentMotion (`.absproj` projects, effect packs and the `am="app.absentmotion"` scene
> tag) are deliberately kept so projects and presets made with AbsentMotion still open in ReGlow.

## Features

- **Timeline editor** — shapes, text, images, video, audio, freehand drawing, groups, reusable
  elements, 3D models, lights and null objects, with trimming, splitting, moving and stretching.
- **Animation** — keyframe graphs with easing, plus motion tracking, puppet warp, path and text animation.
- **Effects** — 251 effects with the Alight Motion names and presets where they exist:
  glow, shake, warp, blur, color, distortion, 3D, AI cut-out / background removal / captioning tools,
  all running on-device.
- **Text** — fonts, per-character styling, text effects and animations.
- **Audio** — multi-track audio, effects, voice recording, captions.
- **Export** — MP4/MOV/WebM/GIF/PNG sequence and project bundles, with **no watermark**.
- **Alight Motion import** — `.prt`, `.xml` layout and `.fla` project import (compat layer).

## Requirements

- Android 13 (API 33) or newer, 64-bit ARM (`arm64-v8a`), Vulkan 1.1 or OpenGL ES 3.0.
- The Compatible build (`-compatible.apk`, Android 8+) and x86_64 builds for Chromebooks are
  upstream build flavours; the ReGlow CI builds the foss arm64 APK (see below).

## Building

Full upstream instructions are in [`docs/BUILD.md`](docs/BUILD.md). In short you need
JDK 21, Android SDK platform 37 / build-tools 37.0.0, NDK 30.0.16248370 and CMake 3.31.6
(about 15 GB free: Skia is built from source).

```sh
git submodule update --init
tools/build_skia.sh
./gradlew :app:assembleFossRelease
```

The GitHub Actions workflow signs release APKs on trusted pushes and manual release builds
using a dedicated ReGlow PKCS#12 release key stored only in repository Actions secrets.
Pull-request checks may build unsigned APKs for validation, but they do not upload those APKs
as release artifacts. See [docs/RELEASE_SIGNING.md](docs/RELEASE_SIGNING.md) for the
one-time secret setup. Local release builds can use an ignored `signing.properties` file.
Debug builds (`assembleFossDebug`) use the standard debug key.

GitHub Actions runs static checks, unit tests, lint and release builds. Every published APK
is checked against the pinned ReGlow release-certificate SHA-256 before it is uploaded.

## What ReGlow changes from AbsentMotion

- App name, launcher icon, violet accent theme and all user-visible branding: **ReGlow**
  (app id `com.reglow.app`; exports are tagged ReGlow and land in `DCIM/ReGlow`, `Documents/ReGlow`).
- No watermark (AbsentMotion already exports without one; ReGlow keeps that).
- In-app updater points at `cezii-pixel/ReGlow` releases and trusts only APKs signed
  with the pinned ReGlow release certificate in `UpdateSource.kt`.
- The community library loads packs from the ReGlow-owned
  [`cezii-pixel/ReGlow-Community`](https://github.com/cezii-pixel/ReGlow-Community)
  repository (seeded empty for now; an optional Cloudflare Worker front is in `backend/`).
  Join the community on Discord: https://discord.gg/TpZsq9WTr

Everything else — engine, effects, tests and tools — is upstream AbsentMotion 5.6.3, unchanged
except for the brand strings above. The version (`version.properties`) is inherited from upstream
for this first ReGlow build.

## Licence

Apache License 2.0 — see [`LICENSE`](LICENSE), [`NOTICE`](NOTICE) and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

Upstream: https://github.com/Comett1225/AbsentMotion
