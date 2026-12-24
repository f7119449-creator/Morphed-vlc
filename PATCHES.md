# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **14 patches** across **1 app** · back to [README](README.md)

---

## VLC (org.videolan.vlc)

**Supported versions:** `3.6.4` `3.6.2`

| Patch | Details |
|---|---|
| **Appearance &amp; snack bar** | Restyles the snack bar color and the player title font. Inspired by the Morphe 'Glass menus', 'Custom font' and 'Theme' patches.<br><sub>Options: Snack bar color, Player title font</sub> |
| **Custom branding (app name)** | Changes the VLC app name shown in the launcher, the system app list and on the About screen. Set at least one option.<br><sub>Options: App name, Full app name</sub> |
| **Disable audio ducking** | Keeps VLC at full volume when short notification sounds play over playback. VLC ducks its volume for notifications and hides the built-in toggle on Android 8+, so without this patch ducking cannot be turned off on modern Android. |
| **Disable update checks** | Prevents VLC from checking for newer versions and showing the update dialog. |
| **Gestures &amp; playback controls** | Enables VLC's hidden fast-play (press and hold to speed up), the rewind/forward seek buttons and the brightness gesture by default, and tunes the fast-play strength and double-tap seek distance. Inspired by the Morphe YouTube gesture patches.<br><sub>Options: Fast play by default, Fast play speed (%), Show rewind / forward buttons, +2 more</sub> |
| **Glass navigation bar** | Translucent glass-style bottom navigation bar with opacity and label sub-settings. Inspired by the Morphe 'Glass navigation bar' patch.<br><sub>Options: Bar opacity (%), Item labels</sub> |
| **Glass player controls** | Tunes the translucency of the player surfaces: quick action chips, playlist panel and the HUD gradient behind the bottom controls. Inspired by the Morphe YouTube 'Glass player control buttons' patch (blur itself needs an extension and is not included).<br><sub>Options: Player surface opacity (%), HUD shade strength (%)</sub> |
| **Hide donation card** | Hides the 'Become a supporter' donation card from the About and More screens. |
| **Material 3 theme (experimental)** | Switches the base app themes from Material Components (M2) to Material 3. |
| **Media notification controls** | Lets you swipe the playback notification away while media plays, and/or always shows rewind/forward in the compact notification. Inspired by the Morphe 'Media notification controls' patch.<br><sub>Options: Dismissible while playing, Rewind/forward in compact view</sub> |
| **Remove What's New popup** | Removes the 'What's New' bottom sheet that VLC shows after updating the app. |
| **Seekbar customization** | Sets a custom color and thickness for the video player seekbar and its thumb. Inspired by the Morphe YouTube 'Seekbar color' patch.<br><sub>Options: Progress / thumb color, Track / buffer color, Track thickness (dp)</sub> |
| **Subtitle defaults** | Changes the default subtitle style: bold, size and boxed background. Inspired by the Morphe YouTube 'Captions' patch.<br><sub>Options: Bold subtitles by default, Subtitle size by default, Boxed background by default</sub> |
| **Video player UI toolkit (stub)** | Experimental stub that lists the player layout resources as a starting point for modern player UI patches. |

---
