package app.vlc.patches.player.subtitles

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.vlc.patches.misc.settings.MorpheCustomPreference
import app.vlc.patches.misc.settings.MorphePreferenceCategory
import app.vlc.patches.misc.settings.MorpheSwitchPreference
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addScreen
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addString
import app.vlc.patches.misc.settings.morpheSettingsPatch
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/vlc/extension/subtitles/SubtitleFontPatch;"

/**
 * Adds a custom subtitle font, chosen in the Morphe settings, following the
 * pattern of the Morphe YouTube patches that let the user upload files in
 * the settings.
 *
 * <p>VLC renders subtitles with libVLC's freetype renderer, which reads the
 * {@code --freetype-font} option from VLCOptions.getLibOptions(): the option
 * value is first tried as a file path and then as a family name. VLC has no
 * font setting of its own (its subtitle screen only styles size, bold, color,
 * shadow and outline), so this patch:
 *
 * <ul>
 * <li>hooks the return of the getter and lets the extension append
 *     {@code --freetype-font=<path>} when the user picked a font;</li>
 * <li>adds a "Subtitles" screen to the Morphe settings with a switch and a
 *     file picker (the extension class FontFilePreference), which copies a
 *     picked .ttf/.otf into the app's private storage and validates it.</li>
 * </ul>
 *
 * <p>A picked font applies to media opened after the libVLC instance is
 * recreated, so the settings screen tells the user to restart playback.
 * The file stays in place across app updates, and turning the switch off
 * restores VLC's own font without deleting the file.
 */
@Suppress("unused")
val customSubtitleFontPatch = patch(
    name = "Custom subtitle font",
    description = "Adds a setting to pick a .ttf or .otf font file for " +
            "subtitles. The font applies to the subtitles of every video, " +
            "on top of the size, color and outline settings of VLC itself.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    dependsOn(morpheSettingsPatch)

    execute {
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
                "invoke-static { v$register }, $EXTENSION_CLASS->addFontOptions(Ljava/util/ArrayList;)V",
            )
        }

        // The strings the file picker of the extension shows.
        addString("morphe_vlc_subtitle_font_none", "No font picked yet")
        addString("morphe_vlc_subtitle_font_current", "Current font: %1\$s")
        addString("morphe_vlc_subtitle_font_invalid", "That file is not a .ttf or .otf font")
    }
}
