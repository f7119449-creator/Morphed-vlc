package app.vlc.extension.gestures;

/**
 * The touch flags of the video touch delegate, added to
 * org.videolan.vlc.gui.video.VideoTouchDelegate by the advanced gestures
 * patch with addPatchInterface. The engine masks out the flags of the
 * gestures it takes over, so VLC and the engine never both act on the same
 * touch.
 */
public interface TouchDelegateHook {

    int patch_getTouchControls();

    void patch_setTouchControls(int controls);
}
