package app.vlc.patches.player.seekbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.vlc.patches.misc.settings.MorpheCustomPreference
import app.vlc.patches.misc.settings.MorpheListPreference
import app.vlc.patches.misc.settings.MorphePreferenceCategory
import app.vlc.patches.misc.settings.MorpheSwitchPreference
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addScreen
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addString
import app.vlc.patches.misc.settings.morpheSettingsPatch
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

private const val EXTENSION_CLASS = "Lapp/vlc/extension/seekbar/SeekbarThumbPatch;"

/**
 * Adds a custom seekbar thumb image, picked in the Morphe settings, as a
 * port of the "Custom seekbar thumb" patch of the Morphe YouTube patches.
 *
 * <p>VLC's video player seekbar is
 * org.videolan.vlc.gui.view.AccessibleSeekBar with the thumb
 * ic_seekbar_thumb. The patch injects the extension hook into the
 * {@code initialize()} helper every constructor of the view calls, and the
 * extension replaces the thumb drawable at the first layout pass with the
 * picked image:
 *
 * <ul>
 * <li>"Fit seekbar" scales the image to the height of the seekbar, the way
 *     the original thumb fills it, capped at 64dp;</li>
 * <li>"Original size" keeps the size the image comes with, capped at 64dp;</li>
 * <li>animated GIFs animate, because the extension wraps the picked drawable
 *     and starts it.</li>
 * </ul>
 *
 * <p>The companion patch "Seekbar customization" of this bundle recolors the
 * stock seekbar with framework tints; both can be combined, and the tint is
 * dropped for the picked image so the image keeps its own colors.
 */
@Suppress("unused")
val customSeekbarThumbPatch = patch(
    name = "Custom seekbar thumb",
    description = "Adds settings to replace the seekbar thumb with a picked " +
            "image or animated GIF, either scaled to fit the seekbar or at its " +
            "own size.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    dependsOn(morpheSettingsPatch)

    execute {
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
            "invoke-static { p0 }, $EXTENSION_CLASS->onSeekBarCreated(Landroid/widget/SeekBar;)V",
        )
    }
}
