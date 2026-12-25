package app.vlc.extension.seekbar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ImageDecoder;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import app.vlc.extension.settings.MorpheSettings;
import app.vlc.extension.utils.Utils;

/**
 * The "Custom seekbar thumb" feature of the VLC Morphe patches, a port of the
 * Morphe YouTube "Custom seekbar thumb" patch to VLC's seekbar view.
 *
 * <p>VLC's video seekbar is {@code org.videolan.vlc.gui.view.AccessibleSeekBar};
 * the patch injects {@link #onSeekBarCreated} into its {@code initialize()}
 * helper, which every constructor calls. The extension replaces the thumb
 * drawable of every seekbar with the picked image, scaled to fit the seekbar
 * height when the "fit seekbar" scale type is selected.
 *
 * <p>The framework sizes a thumb from the drawable's intrinsic size, and it
 * draws an {@code AnimatedImageDrawable} (a GIF) ignoring the bounds set on
 * it, so the picked drawable is wrapped in {@link ScaledThumbDrawable}, which
 * reports a scaled intrinsic size and scales the canvas when it draws.
 */
public final class SeekbarThumbPatch {

    public static final String THUMB_FILE_NAME = "morphe_vlc_seekbar_thumb";
    private static final String TEMP_THUMB_FILE_NAME = "morphe_vlc_seekbar_thumb.tmp";

    /**
     * Largest width and height of the thumb.
     */
    private static final int MAX_THUMB_SIZE_DP = 64;
    /**
     * A thumb that fits the seekbar gets the height of the seekbar, but at
     * least this much, so it stays usable on a thin bar.
     */
    private static final int MIN_FIT_HEIGHT_DP = 24;

    @Nullable
    private static Drawable thumbDrawable;
    @Nullable
    private static String loadedFileName;
    private static WeakReference<SeekBar> seekbarRef = new WeakReference<>(null);

    private SeekbarThumbPatch() {
    }

    /**
     * Injection point, called from {@code AccessibleSeekBar.initialize()}.
     */
    public static void onSeekBarCreated(SeekBar seekbar) {
        try {
            final Context context = seekbar.getContext();
            if (!isThumbEnabled(context)) {
                return;
            }
            seekbarRef = new WeakReference<>(seekbar);
            // The view is not measured yet, so the thumb is applied at the
            // first layout pass, when the height of the seekbar is known.
            seekbar.addOnLayoutChangeListener((view, left, top, right, bottom,
                    oldLeft, oldTop, oldRight, oldBottom) -> applyThumb(seekbar));
        } catch (Exception ignored) {
            // A broken setting must never break the player.
        }
    }

    private static boolean isThumbEnabled(Context context) {
        return MorpheSettings.getBoolean(context, "morphe_vlc_seekbar_thumb_enabled", false)
                && !getPersistedFileName(context).isEmpty();
    }

    private static String getPersistedFileName(Context context) {
        return MorpheSettings.getString(context, "morphe_vlc_seekbar_thumb_file", "");
    }

    /**
     * Replaces the thumb of the seekbar with the picked image.
     */
    private static void applyThumb(SeekBar seekbar) {
        try {
            final Context context = seekbar.getContext();
            if (!isThumbEnabled(context)) {
                return;
            }
            final Drawable thumb = getThumbDrawable(context);
            if (thumb == null) {
                return;
            }

            float scale = 1;
            if ("fit".equals(MorpheSettings.getString(
                    context, "morphe_vlc_seekbar_thumb_scale", "fit"))) {
                // The original thumb is as tall as the seekbar itself.
                final int fitHeight = Math.max(Utils.dp(context, MIN_FIT_HEIGHT_DP),
                        Math.min(seekbar.getHeight(), Utils.dp(context, MAX_THUMB_SIZE_DP)));
                if (thumb.getIntrinsicHeight() > 0) {
                    scale = (float) fitHeight / thumb.getIntrinsicHeight();
                }
            }
            if (thumb.getIntrinsicWidth() > 0 && thumb.getIntrinsicHeight() > 0) {
                scale = Math.min(scale, (float) Utils.dp(context, MAX_THUMB_SIZE_DP)
                        / Math.max(thumb.getIntrinsicWidth(), thumb.getIntrinsicHeight()));
            }

            final ScaledThumbDrawable scaled = new ScaledThumbDrawable(thumb, scale);
            seekbar.setThumbTintList(null); // The image is not a white glyph.
            seekbar.setThumb(scaled);
            scaled.start();
        } catch (Exception ignored) {
        }
    }

    @Nullable
    private static Drawable getThumbDrawable(Context context) {
        final String fileName = getPersistedFileName(context);
        if (!fileName.equals(loadedFileName)) {
            loadedFileName = fileName;
            thumbDrawable = fileName.isEmpty() ? null : loadThumbDrawable(context);
        }
        return thumbDrawable;
    }

    @Nullable
    private static Drawable loadThumbDrawable(Context context) {
        final File file = new File(context.getFilesDir(), THUMB_FILE_NAME);
        if (!file.isFile()) {
            // Settings were imported from another installation.
            return null;
        }
        try {
            return decodeThumb(context, file);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Picked images can be any size, so they are decoded close to the largest
     * thumb size, the same way the YouTube patch decodes its thumbs.
     */
    @Nullable
    private static Drawable decodeThumb(Context context, File file) throws Exception {
        final int maxSize = Utils.dp(context, MAX_THUMB_SIZE_DP);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            final ImageDecoder.Source source = ImageDecoder.createSource(file);
            return ImageDecoder.decodeDrawable(source, (decoder, info, result) -> {
                // Hardware bitmaps cannot be drawn everywhere a thumb is drawn.
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                final android.util.Size size = info.getSize();
                final float scale = Math.min(1,
                        (float) maxSize / Math.max(size.getWidth(), size.getHeight()));
                decoder.setTargetSize(
                        Math.max(1, Math.round(size.getWidth() * scale)),
                        Math.max(1, Math.round(size.getHeight() * scale)));
            });
        }

        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), options);
        final int largestSide = Math.max(options.outWidth, options.outHeight);
        options.inSampleSize = 1;
        while (largestSide / (options.inSampleSize * 2) >= maxSize) {
            options.inSampleSize *= 2;
        }
        options.inJustDecodeBounds = false;
        final Bitmap bitmap = BitmapFactory.decodeFile(file.getPath(), options);
        return bitmap == null ? null : new BitmapDrawable(context.getResources(), bitmap);
    }

    /**
     * Copies a picked image into the app's private storage.
     *
     * @return The display name of the image, or null if it was not an image.
     */
    public static String importThumbFile(Context context, Uri uri) {
        final File temp = new File(context.getFilesDir(), TEMP_THUMB_FILE_NAME);
        try {
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in == null) {
                    return null;
                }
                Files.copy(in, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            if (decodeThumb(context, temp) == null) {
                temp.delete();
                return null;
            }
            final String displayName = uri.getLastPathSegment();
            if (!temp.renameTo(new File(context.getFilesDir(), THUMB_FILE_NAME))) {
                return null;
            }
            return displayName == null ? THUMB_FILE_NAME : displayName;
        } catch (Exception ex) {
            temp.delete();
            return null;
        }
    }

    public static void setThumbEnabled(Context context, boolean enabled) {
        MorpheSettings.putBoolean(context, "morphe_vlc_seekbar_thumb_enabled", enabled);
    }

    /**
     * Loads the thumb file again on the next layout pass.
     */
    public static void reloadThumb() {
        loadedFileName = null;
        final SeekBar seekbar = seekbarRef.get();
        if (seekbar != null) {
            applyThumb(seekbar);
        }
    }

    /**
     * Draws the picked image scaled to the size the framework asks for, and
     * starts it when it is animated. Scaled on the canvas, because an
     * {@code AnimatedImageDrawable} ignores the bounds set on it.
     */
    private static final class ScaledThumbDrawable extends Drawable implements Animatable, Drawable.Callback {
        private final Drawable thumb;
        private final float scale;

        ScaledThumbDrawable(Drawable thumb, float scale) {
            this.thumb = thumb;
            this.scale = Math.max(0.01f, scale);
            thumb.setBounds(0, 0, thumb.getIntrinsicWidth(), thumb.getIntrinsicHeight());
            thumb.setCallback(this);
        }

        @Override
        public void invalidateDrawable(@NonNull Drawable who) {
            invalidateSelf();
        }

        @Override
        public void scheduleDrawable(@NonNull Drawable who, @NonNull Runnable what, long when) {
            scheduleSelf(what, when);
        }

        @Override
        public void unscheduleDrawable(@NonNull Drawable who, @NonNull Runnable what) {
            unscheduleSelf(what);
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.max(1, Math.round(thumb.getIntrinsicWidth() * scale));
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.max(1, Math.round(thumb.getIntrinsicHeight() * scale));
        }

        @Override
        public void draw(Canvas canvas) {
            final Rect bounds = getBounds();
            final int saveCount = canvas.save();
            canvas.translate(bounds.left, bounds.top);
            canvas.scale(scale, scale);
            thumb.draw(canvas);
            canvas.restoreToCount(saveCount);
        }

        @Override
        public void setAlpha(int alpha) {
            thumb.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            thumb.setColorFilter(colorFilter);
        }

        @Deprecated
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public void start() {
            if (thumb instanceof Animatable) {
                ((Animatable) thumb).start();
            }
        }

        @Override
        public void stop() {
            if (thumb instanceof Animatable) {
                ((Animatable) thumb).stop();
            }
        }

        @Override
        public boolean isRunning() {
            return thumb instanceof Animatable && ((Animatable) thumb).isRunning();
        }
    }
}
