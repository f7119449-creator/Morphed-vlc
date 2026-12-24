# 🧩 Morphe patches for VLC for Android

[Morphe](https://github.com/MorpheApp) patches for **VLC for Android**
(`org.videolan.vlc`, mobile build) — removes nags, restores hidden settings as
defaults and modernizes the UI, inspired by the official Morphe
YouTube / YouTube Music patches.

Patches for apps I like.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager:

```
https://github.com/f7119449-creator/Morphed-vlc
```

> ℹ️ The bundle name, version and download URL shown in Morphe Manager come
> from the `about { ... }` block in `patches/build.gradle.kts` and from the
> `patches-bundle.json` file that `release.yml` publishes with every release.
> A wrong `about { source = ... }` URL is the #1 cause of
> "unnamed, patch metadata not found" in Manager — it must point at exactly
> this repository.

<a href="https://morphe.software/add-source?github=f7119449-creator/Morphed-vlc">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 What is patched

| Patch | Kind | Notes |
|---|---|---|
| Remove What's New popup | bytecode | default on |
| Disable update checks | bytecode | default on |
| Disable audio ducking | bytecode | default on; restores a preference VLC hides on Android 8+ |
| Hide donation card | resource XML | default on |
| Custom branding (app name) | resource XML | option |
| Material 3 theme (experimental) | resource XML | opt-in |
| Gestures & playback controls | resource XML | fast-play, seek buttons, brightness gesture on by default (options) |
| Subtitle defaults | resource XML | bold / size / background defaults (options) |
| Seekbar customization | resource XML | color + thickness (options) |
| Glass player controls | resource XML | surface + HUD gradient opacity (options) |
| Media notification controls | bytecode | dismissible while playing, compact rewind/forward (options) |
| Glass navigation bar | resource XML | opacity + label visibility (options) |
| Appearance & snack bar | resource XML | snack bar color, player title font (options) |
| Video player UI toolkit (stub) | discovery | starting point for modern player UI work |

Every patch is verified against the VLC upstream sources of both `master` and
the `3.x.x` maintenance branch (what 3.6.x releases ship from), and the whole
bundle compiles against Morphe Patcher 2.9.0. The full per-feature mapping
(what could be ported, what VLC already has, what needs an extension) is in
[docs/FEATURE-MAPPING.md](docs/FEATURE-MAPPING.md).

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/f7119449-creator/Morphed-vlc/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**14 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**VLC**](PATCHES.md#vlc-orgvideolanvlc) | 14 | `3.6.4`, `3.6.2` | [`org.videolan.vlc`](https://play.google.com/store/apps/details?id=org.videolan.vlc) |
<!-- PATCHES_END -->

## 🚀 Getting this into Morphe Manager

Manager does not read the source files of a repository — it reads the release
metadata that the template's release workflow generates. The flow:

1. Create a GitHub repository (e.g. `morphe-vlc-patches`), push **all branches**
   of this project: `main` (stable) and `dev` (development).
2. In repo **Settings > Actions > General > Workflow permissions**, enable
   "Allow GitHub Actions to create and approve pull requests".
3. Commit with semantic messages — only `feat:` / `fix:` / `perf:` commits on
   `main` or `dev` trigger a release (`chore:`/docs do not).
4. [release.yml](.github/workflows/release.yml) (semantic-release) then:
   builds `patches-<version>.mpp`, publishes it as a GitHub release asset,
   generates the patch list into this README, and commits the filled
   `patches-bundle.json` back to the repo.
5. **From the first release on**, Morphe Manager detects this repository when
   you add it as a source (or use the button above). Before the first release,
   Manager can only show "unnamed, patch metadata not found" — that is
   expected, not an error in your setup.
6. Optional: enable signed releases — run `./gradlew generateSigningKey`,
   commit `morphe-signing.pub`, add the private key as the `MORPHE_SIGNING_KEY`
   secret. Manager then refuses tampered/changed releases.

## 🧑‍💻 Dev usage

- **Make all changes to the `dev` branch.**
- For local development work build your patches using
  `./gradlew buildAndroid` to generate the mpp file found in
  `patches/build/libs/patches-*.mpp`. Apply your patches locally using the
  [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) tool (or the
  bundled `./patch.sh path/to/vlc.apk`) like any other patch bundle.
- Use only 3 commit message types: `feat:`, `fix:`, `chore:`. `fix:`/`feat:`
  create releases; `chore:` does not.
- Users can apply your dev branch releases by enabling `pre-release` in Morphe
  Manager patch sources.
- When `dev` is ready, merge it into `main` (no squash) for a stable release.
- **Always release via release.yml** — do not create releases by hand; many
  generated files (`patches-list.json`, `patches-bundle.json`, `PATCHES.md`,
  `CHANGELOG.md`) must be updated together.
- Do not force-push semantic-release commits.

## 🛠️ Building locally

```sh
./gradlew buildAndroid
# output: patches/build/libs/patches-*.mpp
./patch.sh /path/to/VLC.apk   # optional: build desktop + patch an APK
```

Requirements: JDK 21 (see [Morphe development docs](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/README.md)).

## 📜 License

VLC Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE).
VLC is a trademark of VideoLAN; this project is not affiliated with VideoLAN
or the Morphe project.
