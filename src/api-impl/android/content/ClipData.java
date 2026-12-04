/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * ClipData + nested Item: clipboard/Intent clip content. AOSP's
 * Item is a plain value holder (text/htmlText/intent/uri with
 * getters and coerce* coercion helpers) and ClipData keeps the
 * ordered Item list plus the description; the fork's earlier
 * version stored nothing (empty constructors, getItemAt null,
 * count 0), so WebChromeClient.FileChooserParams.parseResult could
 * not read a file chooser's clip. Same public surface as Android's
 * android.content.ClipData (all six Item constructors, the copy
 * constructor, newHtmlText/newIntent, Parcelable).
 * Deviation: the coerce* helpers skip AOSP's ContentResolver-based
 * HTML/styled-text conversion (no remote-text machinery in the
 * fork) and return the stored text/uri string - Android's answer
 * when the extra forms are absent.
 */
package android.content;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;

public class ClipData implements Parcelable {

    public static class Item {

        private final CharSequence mText;
        private final String mHtmlText;
        private final Intent mIntent;
        private final Uri mUri;

        public Item(CharSequence text) {
            mText = text;
            mHtmlText = null;
            mIntent = null;
            mUri = null;
        }

        public Item(CharSequence text, String htmlText) {
            mText = text;
            mHtmlText = htmlText;
            mIntent = null;
            mUri = null;
        }

        public Item(Intent intent) {
            mText = null;
            mHtmlText = null;
            mIntent = intent;
            mUri = null;
        }

        public Item(Uri uri) {
            mText = null;
            mHtmlText = null;
            mIntent = null;
            mUri = uri;
        }

        public Item(CharSequence text, Intent intent, Uri uri) {
            mText = text;
            mHtmlText = null;
            mIntent = intent;
            mUri = uri;
        }

        public Item(CharSequence text, String htmlText, Intent intent, Uri uri) {
            mText = text;
            mHtmlText = htmlText;
            mIntent = intent;
            mUri = uri;
        }

        public CharSequence getText() {
            return mText;
        }

        public String getHtmlText() {
            return mHtmlText;
        }

        public Intent getIntent() {
            return mIntent;
        }

        public Uri getUri() {
            return mUri;
        }

        /* Deviation: AOSP resolves content:// through a
         * ContentResolver query and builds styled spans; the fork
         * returns the plain text, or the uri string when no text
         * was set - Android's fallback for unresolvable content. */
        public CharSequence coerceToText(android.content.Context context) {
            if (mText != null) {
                return mText;
            }
            return mUri != null ? mUri.toString() : "";
        }

        public String coerceToHtmlText(android.content.Context context) {
            if (mHtmlText != null) {
                return mHtmlText;
            }
            return mText != null ? mText.toString() : coerceToText(context).toString();
        }

        public CharSequence coerceToStyledText(android.content.Context context) {
            return coerceToText(context);
        }
    }

    private final ClipDescription mDescription;
    private final List<Item> mItems = new ArrayList<Item>();

    public ClipData(ClipDescription description, Item item) {
        mDescription = description;
        if (item != null) {
            mItems.add(item);
        }
    }

    public ClipData(CharSequence label, String[] mimeTypes, Item item) {
        mDescription = new ClipDescription(label, mimeTypes);
        if (item != null) {
            mItems.add(item);
        }
    }

    public ClipData(ClipData data) {
        mDescription = data.mDescription;
        mItems.addAll(data.mItems);
    }

    public static ClipData newPlainText(CharSequence label, CharSequence text) {
        return new ClipData(new ClipDescription(label,
                new String[] { ClipDescription.MIMETYPE_TEXT_PLAIN }), new Item(text));
    }

    public static ClipData newHtmlText(CharSequence label, CharSequence text,
            String htmlText) {
        return new ClipData(new ClipDescription(label,
                new String[] { ClipDescription.MIMETYPE_TEXT_PLAIN,
                        ClipDescription.MIMETYPE_TEXT_HTML }),
                new Item(text, htmlText));
    }

    public static ClipData newRawUri(CharSequence label, Uri uri) {
        return new ClipData(new ClipDescription(label,
                new String[] { ClipDescription.MIMETYPE_TEXT_PLAIN }), new Item(uri));
    }

    public static ClipData newUri(ContentResolver resolver, CharSequence label, Uri uri) {
        return new ClipData(new ClipDescription(label,
                new String[] { ClipDescription.MIMETYPE_TEXT_URILIST }), new Item(uri));
    }

    public static ClipData newIntent(CharSequence label, Intent intent) {
        return new ClipData(new ClipDescription(label,
                new String[] { ClipDescription.MIMETYPE_TEXT_INTENT }), new Item(intent));
    }

    public ClipDescription getDescription() {
        return mDescription;
    }

    @Deprecated
    public void addItem(Item item) {
        if (item != null) {
            mItems.add(item);
        }
    }

    public void addItem(ContentResolver resolver, Item item) {
        if (item != null) {
            mItems.add(item);
        }
    }

    /* AOSP throws IndexOutOfBoundsException past the end. */
    public Item getItemAt(int index) {
        return mItems.get(index);
    }

    public int getItemCount() {
        return mItems.size();
    }

    /* AOSP's ClipData is Parcelable (cross-process clipboard); the
     * fork's Intent/extras plumbing keeps it in-process, but the
     * interface and the wire format methods are declared so apps
     * type against it. describeContents/writeToParcel carry the
     * items as a flattened list. */
    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(mDescription.getLabel().toString());
        out.writeInt(mItems.size());
        for (Item item : mItems) {
            out.writeString(item.getText() != null ? item.getText().toString() : null);
            out.writeString(item.getHtmlText());
            out.writeParcelable(item.getIntent(), flags);
            out.writeParcelable(item.getUri(), flags);
        }
    }

    public static final Parcelable.Creator<ClipData> CREATOR =
            new Parcelable.Creator<ClipData>() {
        @Override
        public ClipData createFromParcel(Parcel in) {
            ClipData data = new ClipData(in.readString(), null, (Item) null);
            int count = in.readInt();
            for (int i = 0; i < count; i++) {
                data.addItem(new Item(in.readString(), in.readString(),
                        (Intent) in.readParcelable(Intent.class.getClassLoader()),
                        (Uri) in.readParcelable(Uri.class.getClassLoader())));
            }
            return data;
        }

        @Override
        public ClipData[] newArray(int size) {
            return new ClipData[size];
        }
    };
}
