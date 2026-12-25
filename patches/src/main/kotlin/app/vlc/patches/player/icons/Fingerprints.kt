package app.vlc.patches.player.icons

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * The one-time inflation of the player HUD, where the bottom HUD and the
 * right HUD column (and with them every icon of the player buttons) come
 * into existence. The icon patch applies the selected style to the buttons
 * when this is done.
 */
internal object OverlayDelegateInitOverlayFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;",
    name = "initOverlay",
    returnType = "V",
    parameters = listOf(),
    // VLC reads its resource ids as fields of its resources module, so the
    // ids appear as static field gets and not as constant literals.
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET,
            definingClass = "Lorg/videolan/vlc/R${'$'}id;",
            name = "player_hud_right_stub",
        ),
        fieldAccess(
            opcode = Opcode.SGET,
            definingClass = "Lorg/videolan/vlc/R${'$'}id;",
            name = "player_hud_stub",
        ),
    ),
)

/**
 * The play/pause button, which VLC sets from code, matched by the drawable
 * ids it sets.
 */
internal object OverlayDelegateUpdatePausePlayFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;",
    name = "updateOverlayPausePlay",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET,
            definingClass = "Lorg/videolan/vlc/R${'$'}drawable;",
            name = "ic_pause_player",
        ),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/widget/ImageView;",
            name = "setImageResource",
            parameters = listOf("I"),
            returnType = "V",
        ),
    ),
)

/**
 * Every call of VLC's video player classes that loads a drawable by id from
 * code, such as the orientation button and the cast button. The single
 * filter is what matchAllMethodIndicesForEach needs.
 */
internal object VideoClassesContextCompatGetDrawableFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/video/",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Landroidx/core/content/ContextCompat;",
            name = "getDrawable",
            parameters = listOf("Landroid/content/Context;", "I"),
            returnType = "Landroid/graphics/drawable/Drawable;",
        ),
    ),
)

/**
 * The same, for the androidx AppCompatResources loader the cast button of
 * the right HUD column uses.
 */
internal object VideoClassesAppCompatGetDrawableFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/video/",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Landroidx/appcompat/content/res/AppCompatResources;",
            name = "getDrawable",
            parameters = listOf("Landroid/content/Context;", "I"),
            returnType = "Landroid/graphics/drawable/Drawable;",
        ),
    ),
)

/**
 * The play/pause icon VLC sets from code with setImageResource, in the
 * overlay delegate only, so the seek icons of the touch delegate keep
 * VLC's own icons.
 */
internal object OverlayDelegateSetImageResourceFingerprint : Fingerprint(
    definingClass = "Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/widget/ImageView;",
            name = "setImageResource",
            parameters = listOf("I"),
            returnType = "V",
        ),
    ),
)
