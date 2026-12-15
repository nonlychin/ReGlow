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
- Community library: packs are fetched from the ReGlow-owned community repository
  [`cezii-pixel/ReGlow-Community`](https://github.com/cezii-pixel/ReGlow-Community),
  seeded with three ReGlow starter packs (a theme, a text-glow preset and the original
  "ReGlow Aurora" effect pack; submits go through pull requests there). The wire format
  string `absentmotion-community` is kept for compatibility. AI model files still stay on
  the upstream `ai-models-*` release assets (pinned to `Comett1225`, the weights' author),
  not derived from the ReGlow home page.
- Version: `version.properties` still says 5.6.3 / 76 for the first ReGlow build. The
  effect catalogue's release history and fastlane changelogs are keyed to those numbers.
  Bump them together (version file, `releases.json`, changelog) in a later release commit.
- Internal identifiers (`app.absentmotion` packages, `Palette.AbsentMotion`, string keys
  such as `keep_absentmotion_open_…`) are not user-visible.

## Roadmap — planned for future releases (not in this build)

The 5.6.3-based build above is mostly upstream AbsentMotion with a ReGlow brand on top.
These are the planned steps to make ReGlow its own product, in rough priority order:

1. **Own community backend — live, growing.** Packs now come from the public
   `cezii-pixel/ReGlow-Community` repository (static `index.json`, free hosting, no
   card), seeded with three ReGlow starter packs (theme, preset, and the original
   Aurora effect pack). No database is involved (Neon/Supabase deliberately unused: the
   catalogue is static files). Remaining: grow the catalogue via pull requests there,
   and decide whether to mirror the upstream-trained AI model weights or keep
   downloading them from upstream releases (credited in `NOTICE`). An optional Cloudflare Worker front
   (`backend/community-worker`, `*.workers.dev`, free plan, no card) is ready to deploy
   with `npm run deploy` after a free Cloudflare signup; pointing the app at its URL is
   a small follow-up patch in `Community.kt` host/prefix checks (see
   `backend/community-worker/README.md`).
2. **Own Discord — done.** The invite in the app (`ReportSheet` fallback, site shortcut,
   and the README the app reads its links from) is now `discord.gg/TpZsq9WTr`. Bug
   reports already go to `cezii-pixel/ReGlow` issues; the legacy upstream Google forms
   in `ReportSheet` still exist as fallbacks and can be dropped later.
3. **Own web/update URLs — template ready.** Free URL template without owning a domain:
   `https://reglow-community.<account-subdomain>.workers.dev` (Worker above) or
   `https://reglow.<account-subdomain>.pages.dev` (Pages). Once a subdomain is claimed,
   set it in: `Community.kt` feed base, `AboutScreen.kt` `WEBSITE`, `tools/site_build.py`
   `SITE_URL`. `HOME_PAGE` stays the GitHub repository (releases/issues live there).
   In-app updates also need a ReGlow release signing key to replace `RELEASE_SIGNER`
   before they can be enabled. A paid domain can come later; nothing breaks meanwhile.
4. **Preview performance — audit done, profiling next.** Upstream preview already has
   dynamic resolution (`shared/cpp/preview.cpp`: offscreen downscaled buffer when the
   preview pixel divisor is above 1, plus `precompose=\"dynamicResolution\"` scenes), so
   blind renderer changes risk regressions; measure first, on a real mid-range phone:
   frame-time p95 while playing and scrubbing a 1080p project with ~15 layers and the
   heaviest effects, per-effect cost from `tools/render_bench` (`run.py` reports ms per
   effect), and draw-call counts. Candidate hotspots identified in
   `shared/cpp/preview.cpp`: the whole-scene copy made on every preview frame while
   solo is active, and the per-cell `drawRect` checkerboard behind transparent
   backgrounds (batch into one path if profiling confirms it). Acceptance target: stable
   60 fps preview at the default quality on a mid-range device, no change to export
   output (export uses the full-res path, `tools/export_check.py` must stay green).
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
