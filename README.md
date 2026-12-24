# 🧩 Morphe patches for VLC for Android

[Morphe](https://github.com/MorpheApp) patches for **VLC for Android**
(`org.videolan.vlc`, mobile build) — removes nags, restores hidden settings as
defaults, modernizes the UI and adds the Morphe YouTube feature set:
in-app settings, player gestures, icon styles, a custom seekbar thumb and
custom subtitle fonts.

Patches for apps I like.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager:

```
https://github.com/f7119449-creator/Morphed-vlc
```

<a href="https://morphe.software/add-source?github=f7119449-creator/Morphed-vlc">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 What is patched

### Foundation

| Patch | Kind | Notes |
|---|---|---|
| Morphe in-app settings | bytecode + extension | Adds a **Morphe** entry to VLC's own settings. Every feature patch below adds its screens there, so everything is configurable in the app — toggles, sliders, pickers — without re-patching. |

### New in 2.0 — the Morphe YouTube feature set

| Patch | Kind | Notes |
|---|---|---|
| Player icon style | bytecode + extension | Six open-source icon families for the player buttons (play, pause, previous, next, rewind, forward, ratio, menu, audio track): **Phosphor thin / light / regular / bold, Microsoft Fluent UI, Ionicons**. Switchable in the app; icons a family does not bundle keep VLC's own. |
| Advanced player gestures | bytecode + extension | The Morphe YouTube gesture family on the video surface: **tap zones to seek**, **hold the sides to seek continuously**, **hold the center for speed**, an adjustable **slide-to-seek** and **volume / brightness swipes** with sensitivity, press-to-engage and haptics. Every gesture is a toggle with its own settings; anything not enabled falls through to VLC's own touch code unchanged. |
| Custom seekbar thumb | bytecode + extension | Pick any image or animated GIF in the app; **"Fit seekbar"** scales it to the height of the seekbar, "Original size" keeps its own size. Animated GIFs animate. |
| Custom subtitle font | bytecode + extension | Pick a **.ttf / .otf font** in the app; it is validated, copied into the app's private storage and passed to libVLC's freetype renderer (`--freetype-font`). Applies on top of VLC's own size, color and outline settings. |

### From 1.0 — VLC fixes and glass UI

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

## ⚙️ Where the settings live

The **Morphe in-app settings** patch follows the pattern of VLC's own
preferences: a "Morphe" entry at the bottom of VLC's settings opens the Morphe
root screen inside the same activity, themed by VLC. The screens are:

- **Player** — player icon style
- **Gestures** — tap zones, hold gestures, slide-to-seek, swipe controls, haptics
- **Seekbar** — custom thumb image and its scale type
- **Subtitles** — custom font file

Every switch takes effect immediately; the font and the thumb are picked with
the system file picker (SAF), validated by magic bytes, and applied by the
extension. Patch-time options in Morphe Manager (colors, opacities, defaults)
complement the in-app settings for everything that needs a rebuild.

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/f7119449-creator/Morphed-vlc/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**14 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**VLC**](PATCHES.md#vlc-orgvideolanvlc) | 14 | `3.6.4`, `3.6.2` | [`org.videolan.vlc`](https://play.google.com/store/apps/details?id=org.videolan.vlc) |
<!-- PATCHES_END -->

## 🚀 Getting development started

1. [Setup](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/README.md) your development environment.
2. Push the repository with **all branches** (release.yml releases from `main` and `dev`).
3. Enable "Allow GitHub Actions to create and approve pull requests" in your repo Settings > Actions > General > Workflow permissions.
4. The bundle metadata lives in [patches/build.gradle.kts](patches/build.gradle.kts) (`about { ... }`) — its `source` URL must match this repository, or Morphe Manager shows "unnamed, patch metadata not found".

## 📄 License

Patches: [GPLv3](LICENSE). The bundled icon families are their own works:
[Phosphor Icons](https://github.com/phosphor-icons/core) (MIT),
[Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons) (MIT),
[Ionicons](https://github.com/ionic-team/ionicons) (MIT) — converted to
Android vector drawables, see the source note inside every file.
