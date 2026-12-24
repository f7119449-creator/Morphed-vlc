package app.vlc.patches.ui

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * Switches the base VLC themes from Material Components (M2) to Material 3 by
 * changing the style parents in the decoded values resources. This is the
 * realistic first step towards the "modern Material 3 Expressive UI" goal:
 *
 * - Theme.VLC.Apearance (light) uses parent Theme.MaterialComponents.Light.NoActionBar
 * - Theme.VLC.Apearance.Black (dark / AMOLED) uses parent Theme.MaterialComponents.NoActionBar
 *
 * The patched APK ships com.google.android.material 1.13.0, which contains the
 * Theme.Material3.* themes, so the new parents resolve at rebuild time.
 *
 * KNOWN LIMITS - read before shipping:
 * - Widget-level styles that extend Widget.MaterialComponents.* keep working
 *   (M2 and M3 styles coexist in the library), but their look changes to M3
 *   defaults wherever the theme no longer overrides them.
 * - M2-only theme attributes referenced by VLC styles (for example
 *   colorPrimaryVariant) are simply not consumed by M3 parents. Nothing
 *   crashes, but colors may need per-attribute follow-up patches.
 * - True Material 3 Expressive (dynamic color, expressive motion, M3E
 *   components) needs extension DEX code, not just theme swaps. See
 *   VideoPlayerUiStubPatch and the extensions module of the patches template
 *   for how to grow from here.
 *
 * This patch is opt-in (default = false) until you have tested it against your
 * VLC build. Inspect the light and dark themes visually before enabling it in
 * a release.
 */
@Suppress("unused")
val material3ThemePatch = patch(
    name = "Material 3 theme (experimental)",
    description = "Switches the base app themes from Material Components (M2) to Material 3.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    execute {
        // Style name in VLC source -> new parent. (Yes, "Apearance" is the real
        // upstream name, typo included.) Style lookups resolve through the
        // resource table, so renaming these keys must match the APK exactly.
        val themeParents = mapOf(
            "Theme.VLC.Apearance" to "Theme.Material3.Light.NoActionBar",
            "Theme.VLC.Apearance.Black" to "Theme.Material3.Dark.NoActionBar",
        )

        var switched = 0
        resourceXmlOrNull("res/values/styles.xml")?.use { styles ->
            themeParents.forEach { (styleName, parent) ->
                styles.elementByAttributeOrNull("name", styleName)
                    ?.setAttribute("parent", parent)
                    ?.let { switched++ }
            }
        } ?: println("[Material3Theme] res/values/styles.xml not found - nothing switched.")

        if (switched == 0) {
            println("[Material3Theme] Neither Theme.VLC.Apearance nor "
                + "Theme.VLC.Apearance.Black was found in styles.xml - nothing switched.")
        }
    }
}
