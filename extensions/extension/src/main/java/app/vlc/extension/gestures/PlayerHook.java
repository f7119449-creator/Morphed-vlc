package app.vlc.extension.gestures;

/**
 * The player controls the gesture engine uses. The advanced gestures patch
 * adds this interface to org.videolan.vlc.gui.video.VideoPlayerActivity with
 * addPatchInterface, where every method is implemented with the same call
 * VLC's own gesture code makes, so the engine acts exactly like VLC.
 */
public interface PlayerHook {

    float patch_getFov();

    long patch_getTime();

    long patch_getLength();

    boolean patch_isSeekable();

    float patch_getRate();

    void patch_setRate(float rate);

    void patch_seekTo(long time);

    boolean patch_isLocked();

    boolean patch_isShowing();

    boolean patch_isPlaylistVisible();

    void patch_toggleOverlay();

    void patch_showInfo(String message);

    void patch_setVolume(int volume);

    void patch_initVolume();

    void patch_doPlayPause();
}
