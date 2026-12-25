package app.vlc.patches.player.gestures

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * The touch handler of the video player, where every gesture of VLC starts.
 * The advanced gestures patch injects the Morphe gesture engine at its head.
 */
internal object VideoTouchDelegateOnTouchEventFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/video/VideoTouchDelegate;",
    name = "onTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    filters = listOf(
        methodCall(
            opcode = com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/view/ScaleGestureDetector;",
            name = "onTouchEvent",
        ),
    ),
)
