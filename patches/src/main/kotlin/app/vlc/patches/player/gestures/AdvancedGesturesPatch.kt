package app.vlc.patches.player.gestures

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addPatchInterface
import app.vlc.patches.misc.settings.MorphePreferenceCategory
import app.vlc.patches.misc.settings.MorpheSeekbarPreference
import app.vlc.patches.misc.settings.MorpheSwitchPreference
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addScreen
import app.vlc.patches.misc.settings.MorphePreferenceRegistry.addString
import app.vlc.patches.misc.settings.morpheSettingsPatch
import app.vlc.patches.shared.Constants.COMPATIBILITY_VLC

private const val EXTENSION_CLASS = "Lapp/vlc/extension/gestures/AdvancedGesturesPatch;"

private const val PLAYER_ACTIVITY = "Lorg/videolan/vlc/gui/video/VideoPlayerActivity;"
private const val TOUCH_DELEGATE = "Lorg/videolan/vlc/gui/video/VideoTouchDelegate;"
private const val PLAYER_HOOK = "Lapp/vlc/extension/gestures/PlayerHook;"
private const val TOUCH_DELEGATE_HOOK = "Lapp/vlc/extension/gestures/TouchDelegateHook;"

/**
 * The advanced gesture suite of the Morphe VLC patches, modelled after the
 * gesture family of the Morphe YouTube patches ("Swipe controls",
 * "Slide to seek", the tap zones of "Tap to seek", the hold gestures of
 * press-and-hold).
 *
 * <p>The patch injects the gesture engine of the extension into the head of
 * {@code VideoTouchDelegate.onTouchEvent}, the funnel every touch on the
 * video surface goes through. The engine implements tap-to-seek zones,
 * hold-to-seek, hold-for-speed, an advanced slide-to-seek and advanced
 * volume/brightness swipe controls, each of them optional and configurable
 * in the Morphe settings screen; everything it does not handle falls through
 * to VLC's own gesture code unchanged.
 *
 * <p>The engine controls the player through the {@code PlayerHook} interface
 * this patch adds to VideoPlayerActivity with addPatchInterface, and turns
 * the gestures it takes over off in VLC's own flag bit set through the
 * {@code TouchDelegateHook} interface it adds to VideoTouchDelegate, so
 * VLC and the engine never both act on the same touch.
 */
@Suppress("unused")
val advancedGesturesPatch = patch(
    name = "Advanced player gestures",
    description = "Adds Morphe-style player gestures to VLC: tap zones to " +
            "seek, hold the sides to seek continuously, hold the center to speed " +
            "up, an adjustable slide-to-seek and volume/brightness swipes with " +
            "sensitivity, press-to-engage and haptics - all configurable in the " +
            "Morphe settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VLC)

    dependsOn(morpheSettingsPatch)

    execute {
        addScreen(
            "gestures",
            title = "Gestures",
            summary = "Tap zones, hold, slide and swipe gestures of the player.",
            preferences = arrayOf(
            MorphePreferenceCategory(
                "Tap to seek",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_tap_seek",
                    title = "Tap to seek",
                    summary = "A single tap in the left or the right edge zone seeks, a tap in the center shows the controls.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_tap_seek_step",
                    title = "Tap seek step",
                    summary = null,
                    default = 10, min = 5, max = 60,
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_tap_seek_zone",
                    title = "Edge zone width",
                    summary = "How far from the edge of the screen a tap still seeks.",
                    default = 25, min = 10, max = 45,
                ),
            ),
            MorphePreferenceCategory(
                "Hold gestures",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_hold_seek",
                    title = "Hold to seek",
                    summary = "Press and hold the left or the right edge zone to seek continuously.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_hold_seek_step",
                    title = "Hold seek step",
                    summary = null,
                    default = 10, min = 1, max = 60,
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_hold_seek_interval",
                    title = "Hold seek interval",
                    summary = "Milliseconds between two hold seek jumps.",
                    default = 500, min = 200, max = 1000,
                ),
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_hold_speed",
                    title = "Hold for speed",
                    summary = "Press and hold the center zone to speed playback up.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_hold_speed_rate",
                    title = "Hold speed",
                    summary = "The playback speed while held, 15 means 1.5x.",
                    default = 20, min = 15, max = 30,
                ),
            ),
            MorphePreferenceCategory(
                "Slide to seek",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_slide_seek",
                    title = "Slide to seek",
                    summary = "A horizontal drag scrubs the position, with a limit you set. Replaces VLC's swipe-to-seek while on.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_slide_seek_max",
                    title = "Slide seek limit",
                    summary = "The furthest one slide can jump, in minutes.",
                    default = 10, min = 1, max = 10,
                ),
            ),
            MorphePreferenceCategory(
                "Swipe controls",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_swipe",
                    title = "Swipe controls",
                    summary = "A vertical drag changes the volume on the right half and the brightness on the left half. Replaces VLC's own swipes while on.",
                ),
                MorpheSeekbarPreference(
                    key = "morphe_vlc_gesture_swipe_sensitivity",
                    title = "Swipe sensitivity",
                    summary = "How much a swipe changes, in percent.",
                    default = 100, min = 25, max = 200,
                ),
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_swipe_press_to_engage",
                    title = "Press to engage",
                    summary = "A swipe only starts after the finger was down for a moment.",
                ),
            ),
            MorphePreferenceCategory(
                "Feedback",
                MorpheSwitchPreference(
                    key = "morphe_vlc_gesture_haptics",
                    title = "Haptic feedback",
                    summary = null,
                    default = true,
                ),
            ),
        ))

        // The strings the gesture overlay of the extension shows.
        addString("morphe_vlc_overlay_volume", "Volume %1\$d%%")
        addString("morphe_vlc_overlay_brightness", "Brightness %1\$d%%")
        addString("morphe_vlc_overlay_unseekable", "This stream cannot be seeked")

        addPlayerHook()
        addTouchDelegateHook()

        // Inject the gesture engine at the head of the touch handler.
        val onTouchEvent = VideoTouchDelegateOnTouchEventFingerprint.method
        val playerField = VideoTouchDelegateOnTouchEventFingerprint.classDef.fields
            .firstOrNull { it.name == "player" }
            ?: throw PatchException("The player field of the touch delegate was not found")

        onTouchEvent.addInstructions(
            0,
            """
                iget-object t0, p0, $TOUCH_DELEGATE->${playerField.name}:${playerField.type}
                invoke-static { p0, p1, t0 }, $EXTENSION_CLASS->onTouchEvent(Ljava/lang/Object;Landroid/view/MotionEvent;Ljava/lang/Object;)Z
                move-result t1
                if-eqz t1, :morphe_gestures_continue
                const/4 t2, 0x1
                return t2
                :morphe_gestures_continue
                nop
            """,
        )
    }
}

/**
 * Adds the {@code PlayerHook} interface to VideoPlayerActivity, with one
 * method per player control the gesture engine needs. The smali bodies are
 * the calls of VLC's own gesture code, so the engine acts exactly like VLC.
 */
private fun addPlayerHook() {
    val playerClass = mutableClassDefBy(PLAYER_ACTIVITY)
    val serviceField = playerClass.fields.firstOrNull { it.name == "service" }
        ?: throw PatchException("The service field of the player activity was not found")
    val service = "${serviceField.definingClass}->service:${serviceField.type}"
    val player = PLAYER_ACTIVITY

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_getFov",
        """
            invoke-virtual { p0 }, $player->getFov${'$'}vlc_android_release()F
            move-result v0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_getTime",
        """
            invoke-virtual { p0 }, $player->getTime()J
            move-result-wide v0
            return-wide v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_getLength",
        """
            iget-object v0, p0, $service
            if-eqz v0, :no_service
            invoke-virtual { v0 }, ${serviceField.type}->getLength()J
            move-result-wide v0
            return-wide v0
            :no_service
            const-wide/16 v0, 0
            return-wide v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_isSeekable",
        """
            iget-object v0, p0, $service
            if-eqz v0, :no_service
            invoke-virtual { v0 }, ${serviceField.type}->isSeekable()Z
            move-result v0
            return v0
            :no_service
            const/4 v0, 0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_getRate",
        """
            iget-object v0, p0, $service
            if-eqz v0, :no_service
            invoke-virtual { v0 }, ${serviceField.type}->getRate()F
            move-result v0
            return v0
            :no_service
            const/high16 v0, 0x3f800000
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_setRate",
        """
            iget-object v0, p0, $service
            if-eqz v0, :no_service
            const/4 v1, 0
            invoke-virtual { v0, p1, v1 }, ${serviceField.type}->setRate(FZ)V
            :no_service
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_seekTo",
        """
            const/4 v0, 1
            invoke-virtual { p0, p1, p2, v0 }, $player->seek(JZ)V
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_isLocked",
        """
            invoke-virtual { p0 }, $player->isLocked()Z
            move-result v0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_isShowing",
        """
            invoke-virtual { p0 }, $player->isShowing()Z
            move-result v0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_isPlaylistVisible",
        """
            invoke-virtual { p0 }, $player->isPlaylistVisible()Z
            move-result v0
            return v0
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_toggleOverlay",
        """
            invoke-virtual { p0 }, $player->getOverlayDelegate()Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;
            move-result-object v0
            invoke-virtual { v0 }, Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;->toggleOverlay()V
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_showInfo",
        """
            invoke-virtual { p0 }, $player->getOverlayDelegate()Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;
            move-result-object v0
            const/16 v1, 0x2ee
            const-string v2, ""
            invoke-virtual { v0, p1, v1, v2 }, Lorg/videolan/vlc/gui/video/VideoPlayerOverlayDelegate;->showInfo(Ljava/lang/String;ILjava/lang/String;)V
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_setVolume",
        """
            invoke-virtual { p0, p1 }, $player->setAudioVolume${'$'}vlc_android_release(I)V
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_initVolume",
        """
            invoke-virtual { p0 }, $player->initAudioVolume${'$'}vlc_android_release()Lkotlin/Unit;
            return-void
        """,
    )

    playerClass.addPatchInterface(
        PLAYER_HOOK,
        "patch_doPlayPause",
        """
            invoke-virtual { p0 }, $player->doPlayPause()V
            return-void
        """,
    )
}

/**
 * Adds the {@code TouchDelegateHook} interface to VideoTouchDelegate, which
 * maps both methods to the {@code touchControls} flag field.
 */
private fun addTouchDelegateHook() {
    val delegateClass = mutableClassDefBy(TOUCH_DELEGATE)
    val touchControlsField = delegateClass.fields.firstOrNull { it.name == "touchControls" }
        ?: throw PatchException("The touchControls field of the touch delegate was not found")

    delegateClass.addPatchInterface(TOUCH_DELEGATE_HOOK, "patch_getTouchControls", touchControlsField)
    delegateClass.addPatchInterface(TOUCH_DELEGATE_HOOK, "patch_setTouchControls", touchControlsField)
}
