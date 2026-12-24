package app.vlc.extension.settings.preference;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import java.io.InputStream;

import app.vlc.extension.seekbar.SeekbarThumbPatch;
import app.vlc.extension.utils.Utils;

/**
 * "Custom seekbar thumb" picker of the Morphe settings.
 *
 * <p>Copies a picked image (or animated GIF) into the app's private storage
 * and tells the seekbar patch to reload it, so the new thumb shows without a
 * restart of anything.
 */
public final class ImageFilePreference extends ImportFilePreference {

    public ImageFilePreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public ImageFilePreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ImageFilePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ImageFilePreference(Context context) {
        super(context);
    }

    @Override
    protected String pickerMimeType() {
        return "image/*";
    }

    @Override
    protected boolean validate(InputStream stream) {
        // Decoding only the bounds fails on non-images, which is what we want.
        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeStream(stream, null, options);
        return options.outWidth > 0 && options.outHeight > 0;
    }

    @Override
    public void onFilePicked(Uri uri) {
        final Context context = getContext();
        if (!isValidFile(uri)) {
            setSummary(Utils.getString(context, "morphe_vlc_seekbar_thumb_invalid"));
            return;
        }

        final String fileName = SeekbarThumbPatch.importThumbFile(context, uri);
        if (fileName == null) {
            setSummary(Utils.getString(context, "morphe_vlc_seekbar_thumb_invalid"));
            return;
        }

        persistString(fileName);
        SeekbarThumbPatch.setThumbEnabled(context, true);
        refreshSummary(context, fileName);
    }

    public void refreshSummary(Context context, @Nullable String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            setSummary(Utils.getString(context, "morphe_vlc_seekbar_thumb_none"));
        } else {
            setSummary(context.getString(
                    Utils.getResourceId(context, "string", "morphe_vlc_seekbar_thumb_current"),
                    fileName));
        }
    }
}
