package app.vlc.patches.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * VLC adaptation of the Morphe appearance family: "Glass menus", "Custom font"
 * and parts of "Theme", scoped to what resource edits can honestly do on VLC.
 *
 * - Snack bar: VLC uses the Material snack bar everywhere (library updates,
 *   playlists, deletion confirmations). Its background is the Material
 *   `design_snackbar_background_color` color resource, so overriding that one
 *   color restyles every snack bar in the app, including in the player.
 *
 * - Player title font: the video title in the player HUD
 *   (res/layout/player_hud_right.xml, ids `player_overlay_title` and
 *   `player_overlay_title_warning`, which decode as `@id/...`) is hard-coded to
 *   `android:fontFamily="sans-serif-light"`. The option switches it to one of
 *   the stock Android font families. A custom TTF file (the full Morphe
 *   "Custom font" feature) needs font assets and is documented as roadmap in
 *   docs/FEATURE-MAPPING.md.
 *
 * - Menus / theming: dialog and menu surfaces follow the app theme; pair this
 *   patch with "Material 3 theme (experimental)" for the modern look. True
 *   frosted-glass menus (Android 12+ RenderEffect blur behind popups) need
 *   extension code and are on the roadmap.
 */
@Suppress("unused")
val glassAppearancePatch = patch(
    name = "Appearance & snack bar",
    description = "Restyles the snack bar color and the player title font. "
        + "Inspired by the Morphe 'Glass menus', 'Custom font' and 'Theme' patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    val snackbarColor by stringOption(
        key = "snackbarColor",
        title = "Snack bar color",
        description = "Hex color (#RRGGBB or #AARRGGBB) for every snack bar in the app. "
            + "Leave empty to keep the stock dark snack bar.",
    )

    val playerTitleFont by stringOption(
        key = "playerTitleFont",
        values = mapOf(
            "Light (VLC default)" to "sans-serif-light",
            "Regular" to "sans-serif",
            "Medium" to "sans-serif-medium",
            "Condensed" to "sans-serif-condensed",
        ),
        title = "Player title font",
        description = "Font family of the media title in the player HUD. "
            + "Leave unset to keep 'sans-serif-light'.",
    )

    execute {
        val hexRegex = Regex("^#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")
        val snackbar = snackbarColor?.trim()?.takeIf { it.isNotEmpty() }
        val font = playerTitleFont

        if (snackbar != null && !hexRegex.matches(snackbar)) {
            throw PatchException("Snack bar color must look like #RRGGBB or #AARRGGBB (got '$snackbar').")
        }
        if (snackbar == null && font == null) {
            throw PatchException("Set at least one appearance option, or disable this patch.")
        }

        snackbar?.let { color ->
            var applied = false
            resourceXmlOrNull("res/values/colors.xml")?.use { colors ->
                val resource = colors.resourceOrNull("design_snackbar_background_color")
                    ?: colors.elementByAttributeOrNull("name", "design_snackbar_background_color")
                if (resource != null) {
                    resource.text = color
                    applied = true
                }
            }
            if (!applied) {
                println("[GlassAppearance] design_snackbar_background_color not found in "
                    + "res/values/colors.xml - snack bar option skipped.")
            }
        }

        font?.let { family ->
            var applied = 0
            resourceXmlOrNull("res/layout/player_hud_right.xml")?.use { hud ->
                listOf("player_overlay_title", "player_overlay_title_warning").forEach { id ->
                    // Compiled ids decode as "@id/..."; an "@+id/..." query would never match.
                    hud.elementByAttributeOrNull("android:id", "@id/$id")
                        ?.setAttribute("android:fontFamily", family)
                        ?.let { applied++ }
                }
            }
            if (applied == 0) {
                println("[GlassAppearance] player_overlay_title / player_overlay_title_warning "
                    + "not found in res/layout/player_hud_right.xml - font option skipped.")
            }
        }
    }
}
