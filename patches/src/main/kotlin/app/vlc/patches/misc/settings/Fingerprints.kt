package app.vlc.patches.misc.settings

import app.morphe.patcher.Fingerprint

/**
 * The click handler of VLC's root settings fragment, where the settings patch
 * routes clicks on the Morphe entry into the extension. VLC does not obfuscate
 * its classes, so the well known name and signature are enough.
 */
internal object PreferencesFragmentOnPreferenceTreeClickFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/preferences/PreferencesFragment;",
    name = "onPreferenceTreeClick",
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;"),
)
