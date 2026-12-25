package app.vlc.patches.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC
import kotlin.math.roundToInt

/**
 * VLC adaptation of the Morphe "Glass navigation bar" patch for YouTube and
 * Reddit, including its sub-settings as patch options in Morphe Manager.
 *
 * The bottom bar is a Material BottomNavigationView (`@+id/navigation` in the
 * layout source, which decodes as `@id/navigation`) in res/layout/main.xml,
 * styled by:
 *
 * - res/drawable/bottom_navigation_background.xml       (light: @color/grey300
 *   shadow layer + @color/white main layer)
 * - res/drawable/bottom_navigation_background_dark.xml  (dark: @color/grey800
 *   shadow layer + @color/grey875 main layer; stock colors: grey300 #e0e0e0,
 *   white #ffffff, grey800 #424242, grey875 #2a2a2a)
 * - `app:labelVisibilityMode="labeled"` hard-coded on both the phone
 *   BottomNavigationView and the tablet NavigationRailView
 *   (`@+id/navigation_rail`).
 *
 * What this patch does today (pure resource edits):
 *
 * - Recolors both drawables to translucent surfaces with the opacity you pick.
 *   The shadow layers keep their stock RGB at a fixed low alpha (33), and the
 *   main layers keep their stock RGB (#ffffff / #2a2a2a) with the alpha you
 *   choose, so the bar simply looks lighter. On builds with an edge-to-edge /
 *   translucent window the content behind it shows through, on opaque windows
 *   it looks like a lighter surface.
 * - Optionally rewrites `app:labelVisibilityMode` on the bottom bar (and the
 *   tablet navigation rail, when present): show all labels, selected tab only,
 *   or icons only.
 *
 * Known limits, on purpose: rounded "floating pill" corners need new drawable
 * elements, and real background blur needs RenderEffect code in an extension
 * DEX. Both are documented in docs/FEATURE-MAPPING.md as the next iteration.
 */
@Suppress("unused")
val glassNavigationBarPatch = patch(
    name = "Glass navigation bar",
    description = "Translucent glass-style bottom navigation bar with opacity and "
        + "label sub-settings. Inspired by the Morphe 'Glass navigation bar' patch.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    val opacityPercent by intOption(
        key = "opacityPercent",
        default = 65,
        title = "Bar opacity (%)",
        description = "How opaque the bar surface is, 10 to 95. Lower = more see-through.",
    )

    val labels by stringOption(
        key = "labels",
        // These strings are encoded into binary XML and must exactly match the
        // enum entries of the material labelVisibilityMode attribute in the
        // app's resource table: auto (-1), unlabeled (0), labeled (1),
        // selected (2). Any other value fails to encode with
        // "Invalid attribute enum/flag/value".
        values = mapOf(
            "Show all labels" to "labeled",
            "Selected tab only" to "selected",
            "Icons only" to "unlabeled",
        ),
        title = "Item labels",
        description = "Overrides the visibility of the tab labels. Leave unset to keep "
            + "VLC's default (labeled).",
    )

    execute {
        val opacity = opacityPercent ?: 65
        if (opacity < 10 || opacity > 95) {
            throw PatchException("Bar opacity must be between 10 and 95 percent (got $opacity).")
        }
        val alpha = ((opacity * 255.0) / 100.0).roundToInt()
            .coerceIn(0, 255)
            .toString(16)
            .padStart(2, '0')
            .uppercase()

        var editedDrawables = 0

        // Light theme: shadow layer keeps its grey at a fixed soft alpha, main
        // layer goes translucent white (stock RGB #ffffff kept).
        resourceXmlOrNull("res/drawable/bottom_navigation_background.xml")?.use { drawable ->
            drawable.elementByAttributeOrNull("android:color", "@color/grey300")
                ?.setAttribute("android:color", "#33e0e0e0")
            drawable.elementByAttributeOrNull("android:color", "@color/white")
                ?.setAttribute("android:color", "#$alpha" + "FFFFFF")
                ?.let { editedDrawables++ }
        } ?: println("[GlassNavBar] light bottom_navigation_background.xml not found.")

        // Dark theme: shadow layer black, main layer translucent #2a2a2a
        // (the stock @color/grey875 value).
        resourceXmlOrNull("res/drawable/bottom_navigation_background_dark.xml")?.use { drawable ->
            drawable.elementByAttributeOrNull("android:color", "@color/grey800")
                ?.setAttribute("android:color", "#33000000")
            drawable.elementByAttributeOrNull("android:color", "@color/grey875")
                ?.setAttribute("android:color", "#$alpha" + "2A2A2A")
                ?.let { editedDrawables++ }
        } ?: println("[GlassNavBar] dark bottom_navigation_background_dark.xml not found.")

        labels?.let { rawMode ->
            // Morphe Manager remembers the values of previously chosen options
            // across bundle versions, and bundles before 2.0 offered the legacy
            // (invalid) enum entry "never" here, so a stale selection can still
            // arrive as "never". Normalize every value that ever existed to the
            // real enum entries of the material labelVisibilityMode attribute
            // (unlabeled / labeled / selected / auto); anything else is rejected
            // with a clear message instead of a binary-XML encode failure.
            val mode = when (rawMode) {
                "never", "unlabeled" -> "unlabeled"
                "labeled" -> "labeled"
                "selected" -> "selected"
                "auto" -> "auto"
                else -> throw PatchException(
                    "The 'Item labels' option has the unknown value '$rawMode'. "
                        + "Open the patch options in Morphe Manager and pick a value again.",
                )
            }
            var applied = 0
            resourceXmlOrNull("res/layout/main.xml")?.use { main ->
                listOf("navigation", "navigation_rail").forEach { id ->
                    // Compiled ids decode as "@id/..."; an "@+id/..." query would never match.
                    main.elementByAttributeOrNull("android:id", "@id/$id")
                        ?.setAttribute("app:labelVisibilityMode", mode)
                        ?.let { applied++ }
                }
            }
            if (applied == 0) {
                println("[GlassNavBar] res/layout/main.xml views not found - label mode skipped.")
            }
        }

        if (editedDrawables == 0 && labels == null) {
            throw PatchException(
                "No navigation bar resources were found in this APK; the patch did nothing.",
            )
        }
    }
}
