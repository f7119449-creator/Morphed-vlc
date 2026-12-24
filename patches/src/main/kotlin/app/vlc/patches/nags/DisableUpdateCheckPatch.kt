package app.vlc.patches.nags

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * Makes AutoUpdate.checkUpdate return null immediately, so VLC never performs
 * the update HTTP request against the nightlies server and never shows the
 * "new version available" UpdateDialog from MainActivity.
 *
 * checkUpdate is a suspend function, so in dex it returns java.lang.Object.
 * Returning null at the start means "completed with no result" to the coroutine
 * machinery; the caller (a fire-and-forget launch in MainActivity) ignores the
 * result, and the listener is never invoked, so this is safe.
 *
 * The manual "Check for updates" button in Settings > Advanced calls
 * checkUpdate with skipChecks = true and is also disabled by this patch. That
 * is intentional: one patch, one concern. If you want to keep the manual check,
 * see the fingerprint and instead null-check the callsites in MainActivity.
 */
@Suppress("unused")
val disableUpdateCheckPatch = patch(
    name = "Disable update checks",
    description = "Prevents VLC from checking for newer versions and showing the update dialog.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VLC)

    execute {
        AutoUpdateCheckFingerprint.method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return-object v0
            """,
        )
    }
}
