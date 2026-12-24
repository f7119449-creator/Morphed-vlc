package app.vlc.patches.audio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Disables audio ducking: VLC no longer lowers its volume to one third while
 * short-lived sounds play over it (notification pings, navigation prompts,
 * spoken assistant replies).
 *
 * Upstream behavior, in VLCAudioFocusHelper.onAudioFocusChange,
 * AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK branch:
 *
 * ```kotlin
 * if (service.isPlaying) {
 *     if (AndroidDevices.isAmazon || podcastPlaying) {
 *         pausePlayback()
 *     } else if (service.settings.getBoolean(AUDIO_DUCKING, true)) {
 *         val volume = service.volume
 *         lossTransientVolume = volume
 *         service.setVolume(volume / 3)
 *     }
 * }
 * ```
 *
 * VLC has a built-in "Lower VLC volume while notifications play" preference
 * (audio_ducking), but its settings UI is hidden on Android 8 and newer
 * (PreferenceVisibilityManager: `AUDIO_DUCKING -> !AndroidUtil.isOOrLater`),
 * while the code still reads it with a default of `true`. On a modern phone
 * ducking is therefore always on and cannot be turned off - which is exactly
 * what this patch fixes, mirroring the "Disable audio ducking" patch of
 * Morphe for YouTube Music.
 *
 * The patch overwrites the move-result of the ducking preference read with 0,
 * so the ducking branch is never entered. Everything else is preserved:
 *
 * - Amazon devices and podcasts still pause instead of ducking.
 * - lossTransientVolume stays -1, so AUDIOFOCUS_GAIN has nothing to restore
 *   and the resume logic is untouched.
 * - Real focus losses (AUDIOFOCUS_LOSS / AUDIOFOCUS_LOSS_TRANSIENT) still pause
 *   playback as required by Android.
 */
@Suppress("unused")
val disableAudioDuckingPatch = patch(
    name = "Disable audio ducking",
    description = "Keeps VLC at full volume when short notification sounds play over playback. "
        + "VLC ducks its volume for notifications and hides the built-in toggle on Android 8+, "
        + "so without this patch ducking cannot be turned off on modern Android.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VLC)

    execute {
        AudioFocusChangeListenerFingerprint.let {
            val moveResult = it.instructionMatches[2]
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

            it.method.addInstructions(moveResult.index + 1, "const/4 v$register, 0x0")
        }
    }
}
