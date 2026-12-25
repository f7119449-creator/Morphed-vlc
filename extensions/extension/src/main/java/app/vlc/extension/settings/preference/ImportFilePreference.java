package app.vlc.extension.settings.preference;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.AttributeSet;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import java.io.IOException;
import java.io.InputStream;

/**
 * A preference that picks a file with the system file picker (SAF).
 *
 * <p>The fragment that shows this preference registers itself as the picker
 * launcher, since a {@link Preference} cannot register an activity result
 * callback on its own. Subclasses implement {@link #onFilePicked(Uri)}.
 */
public abstract class ImportFilePreference extends Preference {

    /**
     * Set by the hosting fragment while it is resumed.
     */
    @Nullable
    private static volatile Picker picker;

    public interface Picker {
        void pick(ImportFilePreference preference);
    }

    public ImportFilePreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public ImportFilePreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ImportFilePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ImportFilePreference(Context context) {
        super(context);
    }

    public static void setPicker(@Nullable Picker value) {
        picker = value;
    }

    /**
     * @return The mime type the file picker offers, such as "image/*".
     */
    protected abstract String pickerMimeType();

    /**
     * Called when the user picked a file. Runs on the main thread.
     */
    public abstract void onFilePicked(Uri uri);

    /**
     * @return Whether the picked stream is a file of the expected kind.
     * The stream is closed by the caller.
     */
    protected abstract boolean validate(InputStream stream) throws IOException;

    public Intent createPickerIntent() {
        final Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(pickerMimeType());
        return intent;
    }

    @Override
    protected void onClick() {
        final Picker current = picker;
        if (current != null) {
            current.pick(this);
        } else {
            setSummary(getSummary() + " (open the screen again to pick a file)");
        }
    }

    /**
     * @return True if the content of the uri passes {@link #validate}.
     */
    public boolean isValidFile(Uri uri) {
        try (InputStream in = getContext().getContentResolver().openInputStream(uri)) {
            return in != null && validate(in);
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * @return The file name that was last picked, or an empty string.
     */
    public String getPersistedFile() {
        return getPersistedString("");
    }
}
