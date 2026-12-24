package app.vlc.patches.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC
import kotlin.math.roundToInt

/**
 * VLC adaptation of the Morphe YouTube "Glass player control buttons" patch:
 * tunes how see-through the player surfaces are.
 *
 * True background blur (Android 12+ RenderEffect) needs extension DEX code and
 * is on the roadmap (see docs/FEATURE-MAPPING.md). This patch delivers the
 * static part of the look with pure resource edits, all verified upstream
 * (3.x.x maintenance branch and master):
 *
 * - `@color/playerbackground` - stock value is ALREADY translucent
 *   (#C0141414, i.e. 75% black). It is the surface color of the five quick
 *   action chips (res/layout/player_hud_right.xml, each Chip sets
 *   `app:chipBackgroundColor="@color/playerbackground"`) and of the in-player
 *   video playlist panel (res/layout/player.xml, `video_playlist_container`).
 *   The option rewrites the ALPHA channel over the same #141414 base, so
 *   chips and panel follow automatically. 0 keeps the stock value.
 * - `@drawable/gradient_hud_player` - the black gradient behind the bottom HUD
 *   controls (id `hud_background` in player.xml). Stock startColor is
 *   @color/status_bar_transparency = #CB000000 (~80% black). The option sets
 *   the start color alpha over black; 80 matches stock, higher values make the
 *   controls more readable, 0 keeps the stock gradient.
 *
 * Color format notes: the patched values are #AARRGGBB hex literals written
 * into res/values/colors.xml / res/drawable/gradient_hud_player.xml.
 *
 * If everything is left at the defaults the patch is a no-op; enable an option
 * to change something.
 */
@Suppress("unused")
val playerGlassButtonsPatch = patch(
    name = "Glass player controls",
    description = "Tunes the translucency of the player surfaces: quick action chips, "
        + "playlist panel and the HUD gradient behind the bottom controls. Inspired "
        + "by the Morphe YouTube 'Glass player control buttons' patch (blur itself "
        + "needs an extension and is not included).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    val surfaceOpacityPercent by intOption(
        key = "surfaceOpacityPercent",
        default = 55,
        title = "Player surface opacity (%)",
        description = "Opacity of the player surface color (@color/playerbackground, "
            + "base #141414): affects the quick action chips and the in-player playlist "
            + "panel. Stock is 75%. 0 keeps the stock value.",
    )

    val hudShadePercent by intOption(
        key = "hudShadePercent",
        default = 80,
        title = "HUD shade strength (%)",
        description = "Opacity of the black gradient behind the bottom controls, 0 to "
            + "100. 80 matches the stock gradient; raise it for more readable "
            + "controls, 0 keeps the stock gradient.",
    )

    execute {
        val surface = surfaceOpacityPercent ?: 0
        if (surface < 0 || surface > 100) {
            throw PatchException("Player surface opacity must be between 0 and 100 (got $surface).")
        }
        val shade = hudShadePercent ?: 0
        if (shade < 0 || shade > 100) {
            throw PatchException("HUD shade strength must be between 0 and 100 (got $shade).")
        }
        if (surface == 0 && shade == 0) {
            throw PatchException("All glass options are at 0 (stock) - nothing to do. "
                + "Set at least one option or disable this patch.")
        }

        // 1. Player surface color: same #141414 base, alpha from the option.
        if (surface > 0) {
            val alpha = ((surface * 255.0) / 100.0).roundToInt()
                .coerceIn(0, 255)
                .toString(16)
                .padStart(2, '0')
                .uppercase()

            resourceXmlOrNull("res/values/colors.xml")?.use { colors ->
                // Color resources are <color name="...">elements: the attribute is
                // the plain "name", and resourceOrNull looks it up in the resource table.
                val element = colors.resourceOrNull("playerbackground")
                    ?: colors.elementByAttributeOrNull("name", "playerbackground")
                if (element != null) {
                    element.text = "#$alpha" + "141414"
                } else {
                    println("[PlayerGlassButtons] @color/playerbackground not found - "
                        + "surface opacity skipped.")
                }
            } ?: println("[PlayerGlassButtons] res/values/colors.xml not found - "
                + "surface opacity skipped.")
        }

        // 2. Stronger / weaker HUD gradient so controls stay readable over the video.
        if (shade > 0) {
            val alpha = ((shade * 255.0) / 100.0).roundToInt()
                .coerceIn(0, 255)
                .toString(16)
                .padStart(2, '0')
                .uppercase()
            resourceXmlOrNull("res/drawable/gradient_hud_player.xml")?.use { gradient ->
                gradient.elementByAttributeOrNull("android:startColor", "@color/status_bar_transparency")
                    ?.setAttribute("android:startColor", "#$alpha" + "000000")
            } ?: println("[PlayerGlassButtons] res/drawable/gradient_hud_player.xml "
                + "not found - HUD shade skipped.")
        }
    }
}
