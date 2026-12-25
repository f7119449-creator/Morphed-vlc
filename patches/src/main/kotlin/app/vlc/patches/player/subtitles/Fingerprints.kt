package app.vlc.patches.player.subtitles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * The method of VLCOptions that builds the list of libVLC options, matched by
 * the freetype size option it writes. The custom subtitle font patch injects
 * the font option of the extension before the list is returned.
 */
internal object VLCOptionsLibOptionsFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/resources/VLCOptions;",
    filters = listOf(
        string("--freetype-rel-fontsize="),
    ),
)
