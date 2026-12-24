package app.vlc.patches.nags

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

/**
 * Makes WhatsNewManager.launchIfNeeded a no-op, so the "What's New" bottom sheet
 * that VLC pops up after an app update is never shown.
 *
 * launchIfNeeded returns void, so inserting a single return-void at index 0 is
 * the complete patch. The announcement tracking code never runs either, which
 * is harmless.
 */
@Suppress("unused")
val removeWhatsNewPopupPatch = patch(
    name = "Remove What's New popup",
    description = "Removes the 'What's New' bottom sheet that VLC shows after updating the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VLC)

    execute {
        WhatsNewManagerFingerprint.method.addInstructions(0, "return-void")
    }
}
