package app.vlc.patches.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches [android.media.AudioManager.OnAudioFocusChangeListener.onAudioFocusChange]
 * of the anonymous listener created inside
 * [VLCAudioFocusHelper.createOnAudioFocusChangeListener].
 *
 * In dex, a Kotlin anonymous object compiles to an inner class named
 * `VLCAudioFocusHelper$createOnAudioFocusChangeListener$1`. The definingClass
 * here uses CONTAINS comparison, so the exact inner class suffix does not matter,
 * and the interface check pins the class even if the name changes.
 *
 * https://github.com/videolan/vlc-android/blob/3.x.x/application/vlc-android/src/org/videolan/vlc/util/VLCAudioFocusHelper.kt
 *
 * The method contains exactly two SharedPreferences.getBoolean calls:
 *
 * - "audio_ducking"   in AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> lowers volume to 1/3
 * - "resume_playback" in AUDIOFOCUS_GAIN -> resumes after a transient loss
 *
 * The filter chain pins the match to the ducking one: the first getBoolean call
 * that follows the "audio_ducking" const-string, immediately followed by its
 * move-result. AUDIO_DUCKING is a Kotlin top-level `const val`
 * (application/tools/src/main/java/org/videolan/tools/Settings.kt), so it is
 * inlined as a const-string instruction at the use site.
 *
 * Verified against the VLC 3.x.x maintenance branch (what 3.6.x releases ship)
 * and master - the file is identical in both.
 */
object AudioFocusChangeListenerFingerprint : Fingerprint(
    definingClass = "VLCAudioFocusHelper\$createOnAudioFocusChangeListener",
    interfaces = listOf("Landroid/media/AudioManager\$OnAudioFocusChangeListener;"),
    name = "onAudioFocusChange",
    parameters = listOf("I"),
    returnType = "V",
    filters = listOf(
        // const-string "audio_ducking" of the CAN_DUCK branch.
        string("audio_ducking"),

        // The ducking preference read:
        // settings.getBoolean("audio_ducking", /* default */ true)
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
            returnType = "Z",
        ),

        // The boolean result lands in a register right after the call.
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
