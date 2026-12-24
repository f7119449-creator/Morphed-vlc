# Feature mapping: Morphe YouTube / YT Music patches to VLC

Research result of the official bundle at
https://github.com/MorpheApp/morphe-patches (patches under
`patches/src/main/kotlin/app/morphe/patches/{youtube,music,shared}/...`, runtime
code under `extensions/...`, injected strings under
`patches/src/main/resources/addresources/...`).

This document maps the nine feature areas requested for VLC to (a) the official
Morphe patch that inspired it, (b) what VLC already ships natively, (c) the
patch added in this bundle, and (d) what remains on the roadmap. Every anchor
(file, id, preference key, class) listed here was verified against the upstream
VLC source at https://github.com/videolan/vlc-android.

Legend: **Added** = new patch in this bundle. **Native** = VLC already ships the
feature, possibly hidden. **Roadmap** = needs an extension DEX (`.mpe`) merged
with `extendWith(...)`, because smali/resource patching cannot express it.

---

## 1. Ambient mode

- Official: **Ambient mode** (`youtube/layout/hide/ambientmode/`). Injects an
  `AmbientLightController` extension that samples decoded frames by hooking
  `MediaCodec.queueInputBuffer` / `releaseOutputBuffer`, blurs them, and paints
  them behind the player UI, plus sub-settings for strength, blur, smoothing
  and power-save behavior.
- VLC: no equivalent exists - libVLC renders frames inside its own pipeline and
  VLC has no ambient code to toggle.
- Status: **Roadmap**. Sketch: `.mpe` extension that receives frames through
  libVLC's video callbacks, downsamples them, and draws a blurred, color-matched
  backdrop behind the player root (`@+id/player_root` in res/layout/player.xml).
  This is the single biggest "wow" feature worth building first, and the
  MediaCodec-hooking approach of the official patch is a useful blueprint.
- Interim substitute: "Glass player controls" gives the player a translucent,
  color-tinted surface treatment without frame sampling.

## 2. Seekbar

- Official: **Seekbar color** ("Hide or set a custom seekbar color"),
  **Custom seekbar thumb**, **Seekbar thumbnail preview**, **Enable tap to
  seek**, **Enable slide to seek**, **Smooth seekbar**
  (`youtube/layout/seekbar/`, `youtube/interaction/seekbar/`).
- VLC native: tap-to-seek and drag-to-seek work out of the box; tapping the
  time labels toggles remaining/elapsed display (`toggleTimeDisplay` on
  `player_overlay_time`); bookmarks render as markers on the seekbar.
- Status: **Added - "Seekbar customization"**. Mechanism: sets
  `android:progressTint` / `android:secondaryProgressTint` /
  `android:progressBackgroundTint` / `android:thumbTint` and optional
  `minHeight`/`maxHeight` directly on `org.videolan.vlc.gui.view.AccessibleSeekBar`
  (`@+id/player_overlay_seekbar` in res/layout/player_hud.xml). The stock
  drawable (`@drawable/po_seekbar_video`: track `@color/grey200transparent`,
  progress `@color/orange800`, thumb `@drawable/ic_seekbar_thumb`) stays in
  place; the framework tints each layer by its `@android:id/*` layer id, so the
  patch survives drawable changes.
- Roadmap: thumbnail preview while scrubbing (needs frame extraction, e.g.
  `MediaMetadataRetriever` for local files in an `.mpe`), custom thumb artwork
  (drawable replacement at patch time).

## 3. Overlay button

- Official: **Hide player overlay buttons** (hide cast / autoplay / captions /
  prev / next, control-button background opacity) and the
  `PlayerOverlayButtonsHookPatch` family that injects extra floating buttons
  (copy video URL, mute, replay, fullscreen alignment...) via extension hooks.
- VLC: the player HUD is a fixed set of overlay buttons plus quick-action
  chips: res/layout/player_hud.xml ids `player_overlay_tracks`,
  `orientation_toggle`, `playlist_previous`, `player_overlay_rewind`,
  `player_overlay_play`, `player_overlay_forward`, `playlist_next`,
  `player_resize`, `player_overlay_adv_function`; chips live in
  res/layout/player_hud_right.xml. Several of these (`rewind`, `forward`,
  `playlist_previous`, `playlist_next`) are `gone` in the layout and only
  appear when the corresponding setting/playlist state allows it.
- Status: **Added (as part of "Gestures & playback controls")** - unlocking
  `enable_seek_buttons` makes the rewind/forward overlay buttons appear, which
  is the closest VLC equivalent of the official "extra player buttons".
- Roadmap: injecting a genuinely new overlay button (e.g. a bookmark chip)
  follows the official pattern: `.mpe` class + hook into
  `VideoPlayerActivity` layout inflation. Hiding any existing button is a
  one-liner with the existing resource API:
  `resourceXmlOrNull("res/layout/player_hud.xml")?.use { it.elementByAttributeOrNull("android:id", "@id/XXX")?.setAttribute("android:visibility", "gone") }`
  (compiled ids decode as `@id/...` - an `@+id/...` query never matches - and
  `elementByAttributeOrNull` returns null instead of throwing when the view is
  absent).

## 4. Player icon style

- Official: **Glass player control buttons** - draws the backgrounds of the
  player control buttons, the video time, the fullscreen quick actions and the
  SponsorBlock skip buttons as frosted glass.
- VLC: player icons are plain `ImageView`s with
  `?attr/selectableItemBackgroundBorderless`; their "surface" is the shared
  `@color/playerbackground` and the HUD gradient
  (`@drawable/gradient_hud_player`, start `@color/status_bar_transparency`).
- Status: **Added - "Glass player controls"**: an opacity slider for
  `@color/playerbackground` (stock value #C0141414 - already translucent;
  affects the five quick-action chips, which reference that same color, and
  the in-player playlist panel) and a configurable HUD shade (stock start
  color #CB000000 = 80% black). The thumb color of
  the seekbar (icon-adjacent styling) is covered by "Seekbar customization".
- Roadmap: swapping the `ic_player_*` icon set for a custom pack (drawable
  replacement), and true blur behind the controls via RenderEffect in an
  `.mpe`.

## 5. Notification media controls

- Official: **Media notification controls** (`shared/misc/medianotification/`) -
  adds options to disable the seekbar and previous/next buttons in the media
  notification and headphone controls.
- VLC native: the playback notification already exposes
  `show_seek_in_compact_notification` behavior - `createPlaybackNotification`
  picks compact actions `intArrayOf(1, 2, 3)` (rewind/play/forward) for
  seekable media when compact seek is requested, else `intArrayOf(0, 2, 4)`
  (previous/play/next); actions are filtered by the media's `enabledActions`.
- Status: **Added - "Media notification controls"** with two options:
  - *Dismissible while playing*: overwrites the boolean argument register right
    before `NotificationCompat.Builder.setOngoing(Z)` inside
    `org.videolan.vlc.gui.helpers.NotificationHelper#createPlaybackNotification`
    (fingerprint in the patch file), so the notification can be swiped away
    while playback continues.
  - *Rewind/forward in compact view*: writes `1` into the
    `seekInCompactView` parameter register (declared parameter index 11, plus
    the receiver for instance methods, resolved via access flags) at the top of
    `createPlaybackNotification`.
- Roadmap: per-action visibility filtering (e.g. hide previous/next for audio)
  - doable with more register-level edits or a small `.mpe` that rebuilds the
    action list.

## 6. Gestures

- Official: **Swipe controls** (full extension host activity with volume/
  brightness zones, press-to-swipe, overlay), **Disable precise seeking
  gesture**, **Double tap to seek** (extra values), **Disable double tap
  actions**, **Disable fullscreen gestures**, **Disable swipe to change
  track**, **Enable swipe to dismiss miniplayer**.
- VLC native (all in Settings > Video > Controls,
  res/xml/preferences_video_controls.xml): `enable_volume_gesture`,
  `enable_brightness_gesture`, `save_brightness`, `enable_swipe_seek`,
  `enable_scale_gesture` (pinch-to-zoom), `enable_double_tap_seek`,
  `video_double_tap_jump_delay`, `enable_double_tap_play`, `enable_fastplay`
  (press-and-hold speed-up = the press-to-2x analog), `fastplay_speed`,
  `enable_seek_buttons`, `video_jump_delay`, `video_long_jump_delay`,
  `video_hud_timeout_in_s`, `lock_use_sensor`.
- Status: **Added - "Gestures & playback controls"**. The gestures exist but
  the best ones ship disabled and are easy to miss: the patch turns
  `enable_fastplay` (plus its `fastplay_speed` strength, 11-80%),
  `enable_seek_buttons` and `enable_brightness_gesture` on by default, and
  optionally sets the double-tap seek distance (`video_double_tap_jump_delay`
  - a VLC custom preference declaring its key in the `app:` namespace,
  `app:key`). Defaults only apply when
  the preference has never been written (fresh install / cleared data) -
  documented in the patch.
- Roadmap: press-to-swipe precision refinements (swipe activation threshold)
  need touch-code changes - `.mpe` territory; not planned for now since VLC's
  implementation is already decent.

## 7. Caption customization

- Official: **Captions** (disable auto-captions, preferred/secondary language,
  more auto-translate languages, stable caption blocks, captions in PiP),
  plus **Disable auto captions**, **Captions in PiP**, etc.
  (`youtube/layout/captions/`).
- VLC native: Settings > Subtitles already exposes size, bold, text color +
  opacity, background box + opacity, shadow, outline + size + color, encoding,
  preferred language and auto-load
  (res/xml/preferences_subtitles.xml keys: `subtitles_presets`,
  `subtitles_autoload`, `subtitle_text_encoding`, `subtitle_preferred_language`,
  `subtitles_size`, `subtitles_bold`, `subtitles_color`,
  `subtitles_color_opacity`, `subtitles_background`,
  `subtitles_background_color`, `subtitles_shadow`, `subtitles_outline`,
  `subtitles_outline_size`).
- Status: **Added - "Subtitle defaults"**: bold, size (16/19/25/32/40) and
  boxed background defaults. Same "defaults only apply on fresh data" caveat as
  the gestures patch.
- Roadmap: custom TTF subtitle font (VLC renders text with libVLC/engine
  styling; a font asset + settings default could ship in an `.mpe`). The
  YouTube-specific parts (auto-translate, PiP captions) do not apply.

## 8. Appearance (glass menus, snack bar, fonts, theming)

- Official: **Glass menus** (frosted flyout menus, Android 12+ blur),
  **Theme** (foreground/background color options), **Custom font** (device font
  or custom TTF instead of YouTube Sans), **Glass thumbnail badges**.
- VLC native: day/night switching plus the black (AMOLED) theme
  (`enable_black_theme`).
- Status:
  - **Added - "Material 3 theme (experimental)"** (existing patch): switches
    `Theme.VLC.Apearance` / `Theme.VLC.Apearance.Black` parents to
    `Theme.Material3.*` - the theming baseline.
  - **Added - "Appearance & snack bar"**: overrides
    `design_snackbar_background_color` in res/values/colors.xml (restyles every
    snack bar app-wide, player included) and switches the player title font
    family (`player_overlay_title` / `player_overlay_title_warning` in
    res/layout/player_hud_right.xml, stock `sans-serif-light`).
- Roadmap: frosted-glass menus need blur behind popups - hook the dialog/
  popup window root views in an `.mpe` and apply
  `RenderEffect.createBlurEffect` (Android 12+); a custom TTF needs a font
  asset merged via the patcher's addresources mechanism plus a
  `fontFamily` override; full M3E component styling continues per the
  roadmap in the Material 3 theme patch.

## 9. Glass navigation bar and its sub-settings

- Official: YouTube ships a glass bottom navigation bar
  (`YouTubeGlassNavigationBar` + `GlassNavigationBarLayout`,
  `GlassBackdrop`, `GlassCapsuleDrawable` in the shared UI library); Reddit
  splits the look into sub-settings implemented as separate extension classes
  (`GlassNavigationBarBlur`, `GlassNavigationBarShine`,
  `GlassNavigationBarRefraction`, `GlassNavigationBarEdge`).
- VLC: the bottom bar is a Material `BottomNavigationView` (`@+id/navigation`)
  in res/layout/main.xml; its background is
  res/drawable/bottom_navigation_background.xml (light: grey300 + white
  layers) / bottom_navigation_background_dark.xml (grey800 + grey875), and
  labels are hard-coded via `app:labelVisibilityMode="labeled"`. Tablets get a
  `NavigationRailView` (`@+id/navigation_rail`) instead.
- Status: **Added - "Glass navigation bar"** with the sub-settings as Morphe
  Manager patch options (the equivalent of the official sub-settings):
  - *Bar opacity (%)* - rewrites the two drawable layer colors to translucent
    surfaces (light: translucent white, dark: translucent near-black; shadow
    layer fixed low alpha).
  - *Item labels* - rewrites `app:labelVisibilityMode` to labeled / selected /
    never.
- Roadmap: rounded "floating pill" bar (needs replacing the layer-list with a
  new rounded drawable - nested element creation at patch time, or shipping the
  drawable through addresources), blur/shine/refraction effects (`.mpe` +
  RenderEffect), and a matching treatment for the tablet navigation rail.

---

## How the options map to Morphe Manager

All sub-settings are Morphe patcher options
(`stringOption` / `intOption` / `booleanOption` from
`app.morphe.patcher.patch`, per
https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md).
Morphe Manager renders them per patch before patching, so users configure
"Glass navigation bar > opacity / labels" exactly like the official YouTube
patch's sub-settings - without adding any in-app preference UI to VLC.

## Roadmap summary (extension / .mpe work)

| Feature | What it needs | Sketch |
|---|---|---|
| Ambient mode | frame sampling + blur | libVLC video callbacks -> downsample -> RenderEffect blur behind `player_root` |
| True blur glass (nav bar, chips, menus) | RenderEffect hooks | inflate-hook key views, apply blur effect on Android 12+ |
| Custom font file (app + subtitles) | font asset | merge TTF via addresources, override `fontFamily` defaults |
| Rounded floating nav pill | new drawable | ship rounded translucent drawable, point `bottom_navigation_background` at it |
| Seekbar thumbnail preview | frame extraction | `MediaMetadataRetriever` overlay while scrubbing (local files) |
| Extra overlay buttons | inflate hook | `.mpe` view added to `quick_actions_container` ChipGroup |

## Verified anchor index

Resource paths are given as they appear in the patched APK (apktool layout);
source links are upstream.

| Anchor | Where | Used by |
|---|---|---|
| `res/xml/preferences_video_controls.xml` keys `enable_fastplay`, `enable_seek_buttons`, `video_double_tap_jump_delay`, `save_brightness` | https://github.com/videolan/vlc-android/blob/master/application/vlc-android/res/xml/preferences_video_controls.xml | Gestures & playback controls |
| `res/xml/preferences_subtitles.xml` keys `subtitles_bold`, `subtitles_size`, `subtitles_background` | https://github.com/videolan/vlc-android/blob/master/application/vlc-android/res/xml/preferences_subtitles.xml | Subtitle defaults |
| `res/layout/player_hud.xml`, `@+id/player_overlay_seekbar` (`AccessibleSeekBar`, `progressDrawable=@drawable/po_seekbar_video`, `thumb=@drawable/ic_seekbar_thumb`) | https://github.com/videolan/vlc-android/blob/master/application/vlc-android/res/layout/player_hud.xml | Seekbar customization |
| `res/layout/player_hud_right.xml` quick-action chips + `player_overlay_title` | https://github.com/videolan/vlc-android/blob/master/application/vlc-android/res/layout/player_hud_right.xml | Glass player controls, Appearance & snack bar |
| `@color/playerbackground`, `@drawable/gradient_hud_player` (`android:startColor=@color/status_bar_transparency`) | player.xml / resources module drawables | Glass player controls |
| `res/drawable/bottom_navigation_background.xml` + `_dark.xml`, `@+id/navigation` in `res/layout/main.xml` | https://github.com/videolan/vlc-android/blob/master/application/vlc-android/res/layout/main.xml | Glass navigation bar |
| `org.videolan.vlc.gui.helpers.NotificationHelper#createPlaybackNotification` (`setOngoing(Z)`, `seekInCompactView` param index 11) | https://github.com/videolan/vlc-android/blob/master/application/vlc-android/src/org/videolan/vlc/gui/helpers/NotificationHelper.kt | Media notification controls |
| `design_snackbar_background_color` (Material lib color, merged into res/values/colors.xml) | Material Components library | Appearance & snack bar |
