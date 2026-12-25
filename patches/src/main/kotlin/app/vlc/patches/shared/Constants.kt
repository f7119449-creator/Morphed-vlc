package app.vlc.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * VLC for Android, mobile build (Play Store / F-Droid).
     *
     * The declarations here tell Morphe Manager which app and which versions these
     * patches target. Manager web-search redirects the user to APKMirror / Uptodown
     * for the declared versions, so only declare versions that exist there.
     *
     * Update this list after you have actually tested a patch against a new VLC
     * release. `version = null` with `isExperimental = true` means "any version,
     * untested".
     */
    val COMPATIBILITY_VLC = Compatibility(
        name = "VLC",
        packageName = "org.videolan.vlc",
        apkFileType = ApkFileType.APK,
        // VLC orange, used as the bundle icon background in Morphe Manager.
        appIconColor = 0xFF8800,
        targets = listOf(
            // Untested future versions, shown with an experimental warning.
            AppTarget(version = null, isExperimental = true),
            // Versions confirmed on APKMirror. Move versions you actually tested
            // out of isExperimental after verifying the patches.
            AppTarget(version = "3.6.4"),
            AppTarget(version = "3.6.2"),
        ),
    )

    // If you later want to support the TV build (org.videolan.tv), add a second
    // Compatibility with formFactor = FormFactor.TV and reference it with
    // compatibleWith(COMPATIBILITY_VLC, COMPATIBILITY_VLC_TV) in each patch.
}
