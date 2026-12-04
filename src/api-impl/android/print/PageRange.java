/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * PageRange: an inclusive start/end page pair passed to
 * PrintDocumentAdapter.onWrite. Same public surface as Android's
 * android.print.PageRange (ALL_PAGES constant with AOSP's -1
 * sentinel and the Parcelable round-trip). Plain holder, no fork
 * deviation.
 */
package android.print;

import android.os.Parcel;
import android.os.Parcelable;

public final class PageRange implements Parcelable {

    /* AOSP's ALL_PAGES sentinel: end -1 means "to the last page". */
    public static final PageRange ALL_PAGES = new PageRange(0, -1);

    private final int mStart;
    private final int mEnd;

    public PageRange(int start, int end) {
        mStart = start;
        mEnd = end;
    }

    PageRange(Parcel source) {
        mStart = source.readInt();
        mEnd = source.readInt();
    }

    public int getStart() {
        return mStart;
    }

    public int getEnd() {
        return mEnd;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(mStart);
        out.writeInt(mEnd);
    }

    public static final Parcelable.Creator<PageRange> CREATOR =
            new Parcelable.Creator<PageRange>() {
        @Override
        public PageRange createFromParcel(Parcel in) {
            return new PageRange(in);
        }

        @Override
        public PageRange[] newArray(int size) {
            return new PageRange[size];
        }
    };
}
