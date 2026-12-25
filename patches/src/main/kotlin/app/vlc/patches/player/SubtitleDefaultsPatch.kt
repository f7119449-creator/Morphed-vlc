package app.vlc.patches.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.vlc.patches.misc.settings.MorpheCustomPreference
import app.vlc.patches.misc.settings.MorphePreferenceCategory
import app.vlc.patches.misc.settings.MorpheSwitchPreference
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addScreen
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addString
import app.vlc.patches.misc.settings.morpheSettingsPatch
import app.vlc.patches.player.subtitles.VLCOptionsLibOptionsFingerprint
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FONT_EXTENSION_CLASS = "Lapp/vlc/extension/subtitles/SubtitleFontPatch;"

/**
 * The subtitles patch of the Morphe VLC patches, the VLC adaptation of the
 * Morphe YouTube "Captions" patches ("Caption customization" and the
 * font handling of the settings).
 *
 * <p>Unlike YouTube, VLC already exposes a full subtitle styling UI
 * (Settings > Subtitles): size, bold, color + opacity, background + opacity,
 * shadow, outline, encoding and preferred language. This patch covers the two
 * things VLC does not ship:
 *
 * <ul>
 * <li><b>Nicer defaults (patch-time options)</b>: changes the default values
 *     of res/xml/preferences_subtitles.xml - `subtitles_bold` (stock false),
 *     `subtitles_size` (stock "16", entries 40 / 32 / 25 / 19 / 16 / 13 / 10
 *     from @array/subtitles_size_values) and `subtitles_background` (stock
 *     false). `android:defaultValue` applies only when the preference has
 *     never been written, so everything stays user-changeable in VLC's own
 *     settings.</li>
 * <li><b>Custom font (extension, in-app settings)</b>: VLC renders subtitles
 *     with libVLC's freetype renderer, which reads the {@code --freetype-font}
 *     option from VLCOptions.getLibOptions(): the option value is first tried
 *     as a file path and then as a family name. VLC has no font setting of
 *     its own, so the patch hooks the return of the getter and lets the
 *     extension append {@code --freetype-font=<path>} when the user picked a
 *     font in the Morphe settings. The "Subtitles" screen hosts a switch and
 *     a file picker (the extension class FontFilePreference), which copies a
 *     picked .ttf/.otf into the app's private storage and validates it. A
 *     picked font applies to media opened after the libVLC instance is
 *     recreated, so the settings screen tells the user to restart playback.
 *     The file stays in place across app updates, and turning the switch off
 *     restores VLC's own font without deleting the file.</li>
 * </ul>
 */
@Suppress("unused")
val subtitleDefaultsPatch = patch(
    name = "Subtitle defaults",
    description = "Changes the default subtitle style (bold, size, boxed background) " +
            "and adds a setting to pick a .ttf or .otf font file for subtitles. The " +
            "font applies to every video, on top of the size, color and outline " +
            "settings of VLC itself. Inspired by the Morphe YouTube 'Captions' patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    dependsOn(morpheSettingsPatch)

    val bold by booleanOption(
        key = "boldByDefault",
        default = true,
        title = "Bold subtitles by default",
        description = "Turns on the 'bold' subtitle setting on fresh installs.",
    )

    val size by stringOption(
        key = "sizeByDefault",
        default = "25",
        values = mapOf(
            "XXL (40)" to "40",
            "XL (32)" to "32",
            "L  (25)" to "25",
            "M  (19)" to "19",
            "S  (16)" to "16",
            "XS (13)" to "13",
            "XXS (10)" to "10",
        ),
        title = "Subtitle size by default",
        description = "Default entry of the subtitle size setting. 'L (25)' (the option "
            + "default) is a bit larger than VLC's own stock default of 16 for better "
            + "readability; pick 'S (16)' to keep VLC's stock default.",
    )

    val background by booleanOption(
        key = "backgroundByDefault",
        default = false,
        title = "Boxed background by default",
        description = "Draws subtitles on a solid background box (helps on busy or "
            + "low-contrast videos).",
    )

    execute {
        // The patch-time defaults of VLC's own subtitle settings.
        val targetSize = size
        if (targetSize != null && targetSize !in listOf("40", "32", "25", "19", "16", "13", "10")) {
            throw PatchException("Subtitle size must be one of 10 / 13 / 16 / 19 / 25 / 32 / 40 "
                + "(got '$targetSize').")
        }

        resourceXmlOrNull("res/xml/preferences_subtitles.xml")?.use { prefs ->
            if (bold == true) {
                prefs.elementByAttributeOrNull("android:key", "subtitles_bold")
                    ?.setAttribute("android:defaultValue", "true")
            }
            if (targetSize != null && targetSize != "16") {
                prefs.elementByAttributeOrNull("android:key", "subtitles_size")
                    ?.setAttribute("android:defaultValue", targetSize)
            }
            if (background == true) {
                prefs.elementByAttributeOrNull("android:key", "subtitles_background")
                    ?.setAttribute("android:defaultValue", "true")
            }
        } ?: throw PatchException("res/xml/preferences_subtitles.xml not found in this APK.")

        // The Morphe settings screen of the custom font.
        addScreen(
            "subtitles",
            title = "Subtitles",
            summary = "How the subtitles are rendered.",
            preferences = arrayOf(
            MorphePreferenceCategory(
                "Font",
                MorpheSwitchPreference(
                    key = "morphe_vlc_subtitle_font_enabled",
                    title = "Use a custom subtitle font",
                    summary = "Uses the picked font file for subtitles. Restart playback after changing this.",
                ),
                MorpheCustomPreference(
                    key = "morphe_vlc_subtitle_font_file",
                    title = "Font file",
                    summary = "Pick a .ttf or .otf file from the device.",
                    tag = "app.vlc.extension.settings.preference.FontFilePreference",
                ),
            ),
        ))

        // The strings the file picker of the extension shows.
        addString("morphe_vlc_subtitle_font_none", "No font picked yet")
        addString("morphe_vlc_subtitle_font_current", "Current font: %1\$s")
        addString("morphe_vlc_subtitle_font_invalid", "That file is not a .ttf or .otf font")

        // Append the font option to the list of libVLC options.
        val libOptions = VLCOptionsLibOptionsFingerprint.method
        val returns = libOptions.implementation?.instructions?.withIndex()
            ?.filter { it.value.opcode == Opcode.RETURN_OBJECT }
            ?.map { it.index }
            ?: throw PatchException("getLibOptions has no code")

        if (returns.isEmpty()) {
            throw PatchException("getLibOptions has no return to inject at")
        }

        // The list register is the one the return reads.
        returns.reversed().forEach { index ->
            val register = libOptions.getInstruction<OneRegisterInstruction>(index).registerA
            libOptions.addInstructions(
                index,
                "invoke-static { v$register }, $FONT_EXTENSION_CLASS->addFontOptions(Ljava/util/ArrayList;)V",
            )
        }
    }
}
