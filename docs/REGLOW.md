# ReGlow fork notes

ReGlow is a rebranded fork of AbsentMotion 5.6.3 (Apache-2.0). This file records what was
changed on top of upstream and what intentionally stayed the same. Upstream build instructions
are in `BUILD.md` in this folder.

## Changed for ReGlow

- Display name everywhere (UI text in 26 languages, About page, home/settings headers,
  onboarding theme card, bug-report headers, clipboard labels): ReGlow.
- Launcher icon and in-app logo: violet background, white R with a magenta spark
  (adaptive icon vectors, `AppLogo`mark, `docs/logo.png`, store icon/feature graphic).
- Default theme accent: orange replaced by a violet/magenta accent (editor accent, home
  accent and the dark palette overrides), or the built-in palette name `AbsentMotion` is now
  `ReGlow`. All contrast ratios were checked against `ThemeTest` thresholds.
- Gradle: `rootProject.name` is ReGlow; the app id is `com.reglow.app`
  (`com.reglow.app.test` for test copies). The Kotlin namespace stays `app.absentmotion`:
  it is internal only and moving it would break JNI registration for no user benefit.
- Export/metadata: Matroska `MuxerApp`/`WritingApp` are ReGlow; media folders are
  `Documents/ReGlow`, `DCIM/ReGlow`, `Music/ReGlow`; camera photos are `ReGlow_…` files in
  `DCIM/ReGlow`; frames default to the title ReGlow; backups are `ReGlow-backup-….absbackup`.
- Updater: home page is now `https://github.com/cezii-pixel/ReGlow`, so release checks point
  at this repository and expect `ReGlow-<version>-foss.apk` assets. The pinned upstream
  release signer (`RELEASE_SIGNER`) is unchanged, so in-app updates stay off until ReGlow
  releases are signed with their own key and that fingerprint is replaced.
- Help/site: help pages (English source and all translations) and site sources now say
  ReGlow; `shared/assets/help` was regenerated with `tools/site_build.py`.
- Licences page template (`tools/gen_licenses.py`) now titles ReGlow and credits upstream;
  `shared/assets/licenses.txt` was regenerated. `NOTICE` gained a ReGlow header above the
  unchanged upstream credit.
- CI: `build.yml` triggers on pushes to `main` (verify + foss arm64 APK); the compat and
  x86_64 jobs only run on tags/PRs/manual dispatches to save CI minutes. The Pages workflow
  no longer auto-deploys (this repository is private; run it manually to publish the site).
  The verify job's lint step is `continue-on-error`: it is killed (exit 137) on current
  runners upstream too (AbsentMotion's own 5.6.3 release run fails verify at the same step
  while all APK jobs pass), so lint output stays visible without blocking the build.
  The compat-test and lint steps also retry once: runners sporadically SIGKILL those
  Gradle invocations (exit 137) as well.

## Intentionally unchanged (file-format compatibility)

- Project/effect file formats: `.absproj`, `.abmfx`, `.absbackup`, the scene attribute
  `am="app.absentmotion"`, the backup header `AbsentMotion backup 1` and the tool listing
  prefix `AbsentMotion tool v2`. Projects made in AbsentMotion or Alight Motion imports
  keep working, and ReGlow projects still open upstream-style readers.
- Community library: preset packs are still fetched from the upstream community repository
  (`AbsentMotion-Community`), because the pack format is shared. AI model files likewise stay
  on the upstream `ai-models-*` release assets; both are pinned to `Comett1225`, not derived
  from the ReGlow home page.
- Version: `version.properties` still says 5.6.3 / 76 for the first ReGlow build. The
  effect catalogue's release history and fastlane changelogs are keyed to those numbers.
  Bump them together (version file, `releases.json`, changelog) in a later release commit.
- Internal identifiers (`app.absentmotion` packages, `Palette.AbsentMotion`, string keys
  such as `keep_absentmotion_open_…`) are not user-visible.

## Roadmap — planned for future releases (not in this build)

The 5.6.3-based build above is mostly upstream AbsentMotion with a ReGlow brand on top.
These are the planned steps to make ReGlow its own product, in rough priority order:

1. **Own community backend.** Effect/preset packs and AI models are currently pinned to
   upstream hosting (`Comett1225/AbsentMotion-Community` and the `ai-models-*` release
   assets), credited in `NOTICE`. That free-rides upstream bandwidth. Move them to a
   ReGlow-owned community repository/server (`cezii-pixel/ReGlow-Community` or a small
   static host), then flip the one-line `COMMUNITY_OWNER` / `MODEL_BASE` pins.
2. **Own Discord.** Create the ReGlow Discord server and replace the upstream invite
   (`discord.gg/xXEHj8Sx8X` in `ReportSheet`) and the upstream bug-report form with
   ReGlow links; bug reports should go to `cezii-pixel/ReGlow` issues.
3. **Own web/update URLs.** Register a ReGlow domain and point `WEBSITE`, `HOME_PAGE`,
   the site generator (`SITE_URL`) and the update channel at it. In-app updates also need
   a ReGlow release signing key to replace `RELEASE_SIGNER` before they can be enabled.
4. **Preview performance.** Profile the preview renderer/playback path (frame times,
   allocations, shader warm-up, texture caching — see `tools/render_bench`) and optimise
   it for smooth playback on mid-range phones.
5. **Original ReGlow effects.** Grow the catalogue with effects designed for ReGlow
   (own names, parameters and looks — not just upstream ports), following the existing
   catalogue/lint/i18n process (`tools/effect_lint.py`, parity and tier checks).
6. **De-identify from AbsentMotion.** Progressively replace upstream internals: Kotlin
   namespace `app.absentmotion` -> `app.reglow` (JNI names, tools, tests), a project
   format migration that still reads `am="app.absentmotion"` files, own screenshots,
   site art and effect thumbnails, and eventually an own 1.x version line.
7. **Bug fixes.** Ongoing, tracked in this repository's issues.

## Known leftovers / TODO

- Fastlane phone screenshots and the site/effects thumbnail images still show the upstream
  application; regenerate them from a ReGlow build.
- The desktop (pc/macos/windows/linux) layers still carry upstream naming internally and
  are not part of the ReGlow Android CI.
- Watermark: neither upstream nor ReGlow adds one.
