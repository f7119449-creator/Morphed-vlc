package app.vlc.patches.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * VLC adaptation of the Morphe YouTube gesture family ("Double tap to seek",
 * "Disable double tap actions", swipe controls and the press-to-speed-up
 * behaviour).
 *
 * VLC already ships the gestures themselves (volume, brightness, swipe-to-seek,
 * pinch-to-zoom, double-tap seek); what is missing compared to YouTube is
 * discoverability and defaults. This patch turns three shipped-but-hidden
 * features on by default and lets you pre-set two of their strengths:
 *
 * - `enable_fastplay` - press and hold anywhere to temporarily speed up
 *   playback (VLC's own version of YouTube's press-to-2x). It exists in
 *   res/xml/preferences_video_controls.xml but defaults to false. Its strength
 *   is `fastplay_speed`, a SeekBarPreference from 11% to 80%, default 20%.
 * - `enable_seek_buttons` - shows the rewind / forward buttons (with the
 *   configured jump delay as the number overlay) in the bottom HUD
 *   (res/layout/player_hud.xml, ids `player_overlay_rewind` /
 *   `player_overlay_forward`, which are `gone` until this pref is on).
 * - `enable_brightness_gesture` - the brightness swipe gesture, off by default.
 *
 * and optionally tunes `video_double_tap_jump_delay`, the double-tap seek
 * distance in seconds (VLC custom org.videolan.vlc.gui.view
 * NumberPickerPreference - note this entry declares its key in the `app`
 * namespace, `app:key`, not `android:key`, which is what the lookup below
 * matches).
 *
 * All keys verified in res/xml/preferences_video_controls.xml on the 3.x.x
 * maintenance branch (what 3.6.x releases ship) and master:
 * https://github.com/videolan/vlc-android/blob/master/application/vlc-android/res/xml/preferences_video_controls.xml
 *
 * IMPORTANT: `android:defaultValue` is applied by the framework only when the
 * preference has never been written (fresh install, or after clearing app
 * data). Users who already toggled these settings keep their choice. This is a
 * defaults patch, not a forced override - deliberately, so users can still
 * turn everything off in VLC settings.
 */
@Suppress("unused")
val gestureEnhancementsPatch = patch(
    name = "Gestures & playback controls",
    description = "Enables VLC's hidden fast-play (press and hold to speed up), the "
        + "rewind/forward seek buttons and the brightness gesture by default, and "
        + "tunes the fast-play strength and double-tap seek distance. Inspired by "
        + "the Morphe YouTube gesture patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    val enableFastplay by booleanOption(
        key = "enableFastplay",
        default = true,
        title = "Fast play by default",
        description = "Press and hold to temporarily speed up playback (VLC's answer to "
            + "YouTube's press-to-speed-up). Applies on fresh installs / cleared data.",
    )

    val fastplaySpeed by intOption(
        key = "fastplaySpeed",
        default = 20,
        title = "Fast play speed (%)",
        description = "How much faster playback gets while fast play is held, 11 to 80 "
            + "(VLC's SeekBarPreference range). Keep 20 for VLC's default.",
    )

    val seekButtons by booleanOption(
        key = "seekButtons",
        default = true,
        title = "Show rewind / forward buttons",
        description = "Shows the seek buttons in the bottom player HUD, using the jump "
            + "delay configured in VLC settings.",
    )

    val brightnessGesture by booleanOption(
        key = "brightnessGesture",
        default = true,
        title = "Brightness gesture by default",
        description = "Turns on the left-edge brightness swipe gesture on fresh installs "
            + "(VLC ships it disabled).",
    )

    val doubleTapSeekSeconds by intOption(
        key = "doubleTapSeekSeconds",
        default = 10,
        title = "Double-tap seek (seconds)",
        description = "Default jump distance for double-tap-to-seek, 5 to 60 seconds. "
            + "Keep 10 to leave VLC's default untouched.",
    )

    execute {
        val seconds = doubleTapSeekSeconds
        if (seconds != null && (seconds < 5 || seconds > 60)) {
            throw PatchException("Double-tap seek must be between 5 and 60 seconds (got $seconds).")
        }
        val speed = fastplaySpeed
        if (speed != null && (speed < 11 || speed > 80)) {
            throw PatchException("Fast play speed must be between 11 and 80 percent (got $speed).")
        }

        resourceXmlOrNull("res/xml/preferences_video_controls.xml")?.use { prefs ->
            if (enableFastplay == true) {
                prefs.elementByAttributeOrNull("android:key", "enable_fastplay")
                    ?.setAttribute("android:defaultValue", "true")
            }
            if (speed != null && speed != 20) {
                prefs.elementByAttributeOrNull("android:key", "fastplay_speed")
                    ?.setAttribute("android:defaultValue", speed.toString())
            }
            if (seekButtons == true) {
                prefs.elementByAttributeOrNull("android:key", "enable_seek_buttons")
                    ?.setAttribute("android:defaultValue", "true")
            }
            if (brightnessGesture == true) {
                prefs.elementByAttributeOrNull("android:key", "enable_brightness_gesture")
                    ?.setAttribute("android:defaultValue", "true")
            }
            if (seconds != null && seconds != 10) {
                // NumberPickerPreference declares its key in the app namespace (app:key),
                // but the default value itself stays android:defaultValue.
                prefs.elementByAttributeOrNull("app:key", "video_double_tap_jump_delay")
                    ?.setAttribute("android:defaultValue", seconds.toString())
            }
        } ?: throw PatchException("res/xml/preferences_video_controls.xml not found in this APK.")
    }
}
