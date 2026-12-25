package app.vlc.patches.player.seekbar

import app.morphe.patcher.Fingerprint

/**
 * The one-time setup helper of VLC's seekbar view, which every constructor
 * calls. The custom thumb patch injects its hook at the head, so every
 * AccessibleSeekBar of the app gets the picked thumb image.
 */
internal object AccessibleSeekBarInitializeFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/view/AccessibleSeekBar;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(),
)
