package app.vlc.patches.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.findInstructionIndicesReversedOrThrow
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

/**
 * VLC adaptation of the Morphe YouTube / YT Music "Media notification controls"
 * patch, which reworks the MediaStyle media notification.
 *
 * VLC builds its playback notification in
 * org.videolan.vlc.gui.helpers.NotificationHelper.createPlaybackNotification
 * (verified upstream, Kotlin object -> instance methods on the singleton):
 *
 * https://github.com/videolan/vlc-android/blob/master/application/vlc-android/src/org/videolan/vlc/gui/helpers/NotificationHelper.kt
 *
 * Relevant stock behaviour:
 *
 * - `builder.setOngoing(playing)`  - while audio/video is playing the
 *   notification cannot be swiped away.
 * - compact view actions: `intArrayOf(1, 2, 3)` (rewind / play-pause /
 *   forward) when the media is seekable and the compact seek setting is on,
 *   otherwise `intArrayOf(0, 2, 4)` (previous / play-pause / next).
 *
 * Options (both off by default, pick what you want):
 *
 * - `dismissible` - forces `setOngoing(false)`, so the notification can be
 *   swiped away while playback continues in the background (VLC keeps the
 *   foreground service; you only lose the remote controls until you reopen the
 *   app). Implemented by overwriting the boolean argument register right
 *   before the `setOngoing` invoke - no other call sites are touched, so the
 *   scan / remote-access notifications stay as they are.
 *
 * - `compactSeekControls` - forces the `seekInCompactView` parameter to true,
 *   so seekable media always shows rewind / play-pause / forward in the
 *   collapsed notification. Implemented by writing 1 into the parameter
 *   register at the top of the method (p-index 11, plus 1 for the receiver on
 *   instance methods, resolved via the access flags).
 */
// Note: a plain val, not const val - the ${'$'} escapes are string templates,
// which are not compile-time constants.
private val SET_ONGOING_CALL =
    "Landroidx/core/app/NotificationCompat${'$'}Builder;->setOngoing(Z)" +
        "Landroidx/core/app/NotificationCompat${'$'}Builder;"

private val playbackNotificationFingerprint = Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/helpers/NotificationHelper;",
    name = "createPlaybackNotification",
    returnType = "Landroid/app/Notification;",
)

val mediaNotificationControlsPatch = patch(
    name = "Media notification controls",
    description = "Lets you swipe the playback notification away while media plays, "
        + "and/or always shows rewind/forward in the compact notification. "
        + "Inspired by the Morphe 'Media notification controls' patch.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    val dismissible by booleanOption(
        key = "dismissible",
        default = false,
        title = "Dismissible while playing",
        description = "The playback notification can be swiped away during playback; "
            + "audio keeps playing in the background.",
    )

    val compactSeekControls by booleanOption(
        key = "compactSeekControls",
        default = false,
        title = "Rewind/forward in compact view",
        description = "For seekable media, the collapsed notification always shows "
            + "rewind / play-pause / forward instead of previous / play-pause / next.",
    )

    execute {
        if (dismissible != true && compactSeekControls != true) {
            throw PatchException("Enable at least one notification option, or disable this patch.")
        }

        val method = playbackNotificationFingerprint.method

        if (dismissible == true) {
            method.apply {
                // Iterate in reverse so the inserted instructions do not shift
                // the indices of the remaining matches.
                findInstructionIndicesReversedOrThrow(methodCall(smali = SET_ONGOING_CALL))
                    .forEach { index ->
                        val argumentRegister = getInstruction<FiveRegisterInstruction>(index).registerD
                        addInstruction(index, "const/4 v$argumentRegister, 0x0")
                    }
            }
        }

        if (compactSeekControls == true) {
            val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
            // seekInCompactView is declared parameter #11 (0-based).
            val seekRegister = 11 + if (isStatic) 0 else 1
            // const/16 is used because parameter p-registers can map past v15.
            method.addInstructions(0, "const/16 p$seekRegister, 0x1")
        }
    }
}
