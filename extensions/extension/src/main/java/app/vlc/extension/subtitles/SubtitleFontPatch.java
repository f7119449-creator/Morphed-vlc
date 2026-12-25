package app.vlc.extension.subtitles;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

import app.vlc.extension.settings.MorpheSettings;

/**
 * The "Custom subtitle font" runtime of the VLC Morphe patches.
 *
 * <p>VLC renders subtitles with libVLC's freetype renderer, which accepts a
 * font file path in the {@code --freetype-font} option (a family name as the
 * fallback). VLC has no font setting of its own, so the patch injects
 * {@link #addFontOptions(ArrayList)} at the return of the method that builds
 * the libVLC options, and this class appends the picked font when the user
 * turned it on.
 *
 * <p>A picked font applies to media opened after the libVLC instance was
 * recreated, so the settings screen tells the user to restart playback.
 */
public final class SubtitleFontPatch {

    /**
     * Fixed name of the imported font inside the app's private storage. The
     * freetype renderer detects the format from the content, so the name has
     * no extension on purpose.
     */
    public static final String FONT_FILE_NAME = "morphe_vlc_subtitle_font";

    private SubtitleFontPatch() {
    }

    /**
     * Injection point, called at every return of the libVLC options builder.
     * The context comes from ActivityThread, since the method this is called
     * from has none of its own.
     */
    public static void addFontOptions(ArrayList<String> options) {
        try {
            final Context context = currentApplication();
            if (context == null || !isFontEnabled(context)) {
                return;
            }
            final File font = new File(context.getFilesDir(), FONT_FILE_NAME);
            if (!font.isFile()) {
                return;
            }
            options.add("--freetype-font=" + font.getAbsolutePath());
        } catch (Exception ignored) {
            // A broken setting must never break playback.
        }
    }

    private static boolean isFontEnabled(Context context) {
        return MorpheSettings.getBoolean(context, "morphe_vlc_subtitle_font_enabled", false);
    }

    /**
     * Copies a picked font into the app's private storage.
     *
     * @param uri The SAF uri of the picked font file.
     * @return The display name of the font, or null when it could not be
     * imported.
     */
    @Nullable
    public static String importFontFile(Context context, Uri uri) {
        final File out = new File(context.getFilesDir(), FONT_FILE_NAME);
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return null;
            }
            Files.copy(in, out.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ex) {
            out.delete();
            return null;
        }
        if (!out.isFile() || out.length() < 4) {
            out.delete();
            return null;
        }
        final String displayName = uri.getLastPathSegment();
        return displayName == null ? FONT_FILE_NAME : displayName;
    }

    public static void setFontEnabled(Context context, boolean enabled) {
        MorpheSettings.putBoolean(context, "morphe_vlc_subtitle_font_enabled", enabled);
    }

    /**
     * @return The application context without an Activity to pass through,
     * or null when it could not be resolved.
     */
    @Nullable
    private static Context currentApplication() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
        } catch (Exception ex) {
            return null;
        }
    }
}
