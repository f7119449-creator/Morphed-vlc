package app.vlc.patches.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * VLC adaptation of the Morphe YouTube seekbar patches ("Seekbar color",
 * "Custom seekbar thumb"): recolors and resizes the video player seekbar.
 *
 * The video player seekbar is
 * `org.videolan.vlc.gui.view.AccessibleSeekBar` with id
 * `@+id/player_overlay_seekbar` in res/layout/player_hud.xml (compiled layout
 * ids decode as `@id/player_overlay_seekbar`, which is what the lookup below
 * matches). Its progress
 * drawable is `@drawable/po_seekbar_video` (background + buffered layer
 * `@color/grey200transparent`, progress layer `@color/orange800`) and the thumb
 * is `@drawable/ic_seekbar_thumb`.
 *
 * Instead of rewriting the drawable, this patch sets the framework tint
 * attributes directly on the seekbar view:
 *
 * - `android:progressTint`        recolors the @android:id/progress layer
 * - `android:secondaryProgressTint` recolors the buffered layer
 * - `android:progressBackgroundTint` recolors the track
 * - `android:thumbTint`           recolors the thumb drawables
 *
 * Tints are applied per-layer by the framework (the layer-list of
 * po_seekbar_video.xml has the proper @android:id layers), so this works for
 * any future drawable VLC ships. `android:minHeight` / `android:maxHeight`
 * (normally `@dimen/seekbar_height`) control the thickness.
 *
 * Color format: #RRGGBB or #AARRGGBB. Leave an option empty / thickness 0 to
 * keep the original value.
 */
@Suppress("unused")
val seekbarStylePatch = patch(
    name = "Seekbar customization",
    description = "Sets a custom color and thickness for the video player seekbar "
        + "and its thumb. Inspired by the Morphe YouTube 'Seekbar color' patch.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    val accentColor by stringOption(
        key = "accentColor",
        title = "Progress / thumb color",
        description = "Hex color (#RRGGBB or #AARRGGBB) for the played part of the "
            + "seekbar and the thumb. Leave empty to keep VLC orange.",
    )

    val trackColor by stringOption(
        key = "trackColor",
        title = "Track / buffer color",
        description = "Hex color for the unplayed track and the buffered part. "
            + "Leave empty to keep the original translucent grey.",
    )

    val thicknessDp by intOption(
        key = "thicknessDp",
        title = "Track thickness (dp)",
        description = "Track height in dp, 2 to 16. 0 keeps the stock "
            + "@dimen/seekbar_height.",
    )

    execute {
        val hexRegex = Regex("^#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")
        val accent = accentColor?.trim()?.takeIf { it.isNotEmpty() }
        val track = trackColor?.trim()?.takeIf { it.isNotEmpty() }
        val thickness = thicknessDp

        if (accent != null && !hexRegex.matches(accent)) {
            throw PatchException("Progress color must look like #RRGGBB or #AARRGGBB (got '$accent').")
        }
        if (track != null && !hexRegex.matches(track)) {
            throw PatchException("Track color must look like #RRGGBB or #AARRGGBB (got '$track').")
        }
        if (thickness != null && (thickness < 0 || (thickness in 1..1) || thickness > 16)) {
            throw PatchException("Track thickness must be 0 (stock) or between 2 and 16 dp.")
        }
        if (accent == null && track == null && (thickness == null || thickness == 0)) {
            throw PatchException("Set at least one seekbar option, or disable this patch.")
        }

        resourceXmlOrNull("res/layout/player_hud.xml")?.use { hud ->
            // Compiled ids decode as "@id/..."; an "@+id/..." query would never match.
            val seekbar = hud.elementByAttributeOrNull("android:id", "@id/player_overlay_seekbar")
                ?: throw PatchException("player_overlay_seekbar not found in player_hud.xml.")

            accent?.let {
                seekbar.setAttribute("android:progressTint", it)
                seekbar.setAttribute("android:thumbTint", it)
            }
            track?.let {
                seekbar.setAttribute("android:progressBackgroundTint", it)
                seekbar.setAttribute("android:secondaryProgressTint", it)
            }
            if (thickness != null && thickness >= 2) {
                seekbar.setAttribute("android:minHeight", "${thickness}dp")
                seekbar.setAttribute("android:maxHeight", "${thickness}dp")
            }
        } ?: throw PatchException("res/layout/player_hud.xml not found in this APK.")
    }
}
