package app.vlc.patches.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.vlc.patches.misc.settings.MorpheCustomPreference
import app.vlc.patches.misc.settings.MorpheListPreference
import app.vlc.patches.misc.settings.MorphePreferenceCategory
import app.vlc.patches.misc.settings.MorpheSwitchPreference
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addScreen
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addString
import app.vlc.patches.misc.settings.morpheSettingsPatch
import app.vlc.patches.player.seekbar.AccessibleSeekBarInitializeFingerprint
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

private const val THUMB_EXTENSION_CLASS = "Lapp/vlc/extension/seekbar/SeekbarThumbPatch;"

/**
 * VLC adaptation of the Morphe YouTube seekbar patches ("Seekbar color",
 * "Custom seekbar thumb"): recolors and resizes the video player seekbar and
 * replaces its thumb with a picked image.
 *
 * <p>The video player seekbar is
 * `org.videolan.vlc.gui.view.AccessibleSeekBar` with id
 * `@+id/player_overlay_seekbar` in res/layout/player_hud.xml (compiled layout
 * ids decode as `@id/player_overlay_seekbar`, which is what the lookup below
 * matches). Its progress
 * drawable is `@drawable/po_seekbar_video` (background + buffered layer
 * `@color/grey200transparent`, progress layer `@color/orange800`) and the thumb
 * is `@drawable/ic_seekbar_thumb`.
 *
 * <p><b>Color and thickness (patch-time options)</b>: instead of rewriting
 * the drawable, the patch sets the framework tint attributes directly on the
 * seekbar view:
 *
 * <ul>
 * <li>`android:progressTint`        recolors the @android:id/progress layer</li>
 * <li>`android:secondaryProgressTint` recolors the buffered layer</li>
 * <li>`android:progressBackgroundTint` recolors the track</li>
 * <li>`android:thumbTint`           recolors the thumb drawables</li>
 * </ul>
 *
 * Tints are applied per-layer by the framework (the layer-list of
 * po_seekbar_video.xml has the proper @android:id layers), so this works for
 * any future drawable VLC ships. `android:minHeight` / `android:maxHeight`
 * (normally `@dimen/seekbar_height`) control the thickness. Color format:
 * #RRGGBB or #AARRGGBB. Leave an option empty / thickness 0 to keep the
 * original value.
 *
 * <p><b>Custom thumb image (extension, in-app settings)</b>: the patch also
 * injects the extension hook into the {@code initialize()} helper every
 * constructor of the view calls, and the extension replaces the thumb
 * drawable at the first layout pass with the image picked in the Morphe
 * settings:
 *
 * <ul>
 * <li>"Fit seekbar" scales the image to the height of the seekbar, the way
 *     the original thumb fills it, capped at 64dp;</li>
 * <li>"Original size" keeps the size the image comes with, capped at 64dp;</li>
 * <li>animated GIFs animate, because the extension wraps the picked drawable
 *     and starts it.</li>
 * </ul>
 *
 * The tint is dropped for the picked image, so the image keeps its own
 * colors.
 */
@Suppress("unused")
val seekbarStylePatch = patch(
    name = "Seekbar customization",
    description = "Sets a custom color and thickness for the video player seekbar, " +
            "and adds settings to replace its thumb with a picked image or animated " +
            "GIF, scaled to fit the seekbar or at its own size. Inspired by the Morphe " +
            "YouTube 'Seekbar color' and 'Custom seekbar thumb' patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    dependsOn(morpheSettingsPatch)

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

        // The Morphe settings screen of the custom thumb.
        addScreen(
            "seekbar",
            title = "Seekbar",
            summary = "The seekbar of the player.",
            preferences = arrayOf(
            MorphePreferenceCategory(
                "Thumb",
                MorpheSwitchPreference(
                    key = "morphe_vlc_seekbar_thumb_enabled",
                    title = "Use a custom thumb image",
                    summary = null,
                ),
                MorpheCustomPreference(
                    key = "morphe_vlc_seekbar_thumb_file",
                    title = "Thumb image",
                    summary = "Pick an image or a GIF from the device.",
                    tag = "app.vlc.extension.settings.preference.ImageFilePreference",
                ),
                MorpheListPreference(
                    key = "morphe_vlc_seekbar_thumb_scale",
                    title = "Scale type",
                    summary = "Fit seekbar scales the image to the height of the seekbar.",
                    default = "fit",
                    entries = listOf(
                        "fit" to "Fit seekbar",
                        "original" to "Original size",
                    ),
                ),
            ),
        ))

        // The strings the file picker of the extension shows.
        addString("morphe_vlc_seekbar_thumb_none", "No image picked yet")
        addString("morphe_vlc_seekbar_thumb_current", "Current image: %1\$s")
        addString("morphe_vlc_seekbar_thumb_invalid", "That file is not an image")

        // Give every AccessibleSeekBar the custom thumb. Injected at the
        // head of the helper every constructor calls, so the rest of the
        // setup of the view stays untouched.
        AccessibleSeekBarInitializeFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $THUMB_EXTENSION_CLASS->onSeekBarCreated(Landroid/widget/SeekBar;)V",
        )
    }
}
