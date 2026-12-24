package app.vlc.patches.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * VLC adaptation of the Morphe YouTube "Captions" patch: changes the defaults
 * of the subtitle engine.
 *
 * Unlike YouTube, VLC already exposes a full subtitle styling UI
 * (Settings > Subtitles): size, bold, color + opacity, background + opacity,
 * shadow, outline, encoding and preferred language. What the Morphe patch does
 * for YouTube - shipping nicer defaults instead of the plain ones - is done
 * here by editing the default values of the preference screen:
 *
 * https://github.com/videolan/vlc-android/blob/master/application/vlc-android/res/xml/preferences_subtitles.xml
 *
 * Keys touched (all verified in the file above, 3.x.x maintenance branch and
 * master):
 *
 * - `subtitles_bold`       (CheckBoxPreference, default false)
 * - `subtitles_size`       (ListPreference, default "16", entries 40 / 32 /
 *                            25 / 19 / 16 / 13 / 10 from @array/subtitles_size_values)
 * - `subtitles_background` (CheckBoxPreference, default false)
 *
 * IMPORTANT: `android:defaultValue` only applies when the preference has never
 * been written (fresh install or cleared data). Everything stays user-changeable
 * in VLC settings.
 */
@Suppress("unused")
val subtitleDefaultsPatch = patch(
    name = "Subtitle defaults",
    description = "Changes the default subtitle style: bold, size and boxed background. "
        + "Inspired by the Morphe YouTube 'Captions' patch.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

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
    }
}
