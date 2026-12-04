/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * PrintDocumentInfo: the document description a
 * PrintDocumentAdapter.onLayoutFinished reports (name, page count,
 * content type, data size). Same public surface as Android's
 * android.print.PrintDocumentInfo: the Builder, the CONTENT_TYPE_*
 * constants and the Parcelable round-trip. The fork's print
 * subsystem is the WebView hook only (no PrintManager print jobs
 * yet), so the values are whatever the adapter reports - plain
 * holder, no deviation.
 */
package android.print;

import android.os.Parcel;
import android.os.Parcelable;

public final class PrintDocumentInfo implements Parcelable {

    public static final int CONTENT_TYPE_DOCUMENT = 0;
    public static final int CONTENT_TYPE_PHOTO = 1;
    public static final int CONTENT_TYPE_UNKNOWN = -1;

    private final String mName;
    private final int mPageCount;
    private final int mContentType;
    private final long mDataSize;

    PrintDocumentInfo(Builder builder) {
        mName = builder.mName;
        mPageCount = builder.mPageCount;
        mContentType = builder.mContentType;
        mDataSize = builder.mDataSize;
    }

    public String getName() {
        return mName;
    }

    public int getPageCount() {
        return mPageCount;
    }

    public int getContentType() {
        return mContentType;
    }

    public long getDataSize() {
        return mDataSize;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeString(mName);
        out.writeInt(mPageCount);
        out.writeInt(mContentType);
        out.writeLong(mDataSize);
    }

    public static PrintDocumentInfo readFromParcel(Parcel parcel) {
        return CREATOR.createFromParcel(parcel);
    }

    public static final Parcelable.Creator<PrintDocumentInfo> CREATOR =
            new Parcelable.Creator<PrintDocumentInfo>() {
        @Override
        public PrintDocumentInfo createFromParcel(Parcel in) {
            Builder builder = new Builder(in.readString());
            builder.setPageCount(in.readInt());
            builder.setContentType(in.readInt());
            builder.mDataSize = in.readLong();
            return builder.build();
        }

        @Override
        public PrintDocumentInfo[] newArray(int size) {
            return new PrintDocumentInfo[size];
        }
    };

    /* AOSP's Builder; the no-arg build() variant is the deprecated
     * one, kept with the same result. */
    public static final class Builder {
        private final String mName;
        private int mPageCount = -1;
        private int mContentType = CONTENT_TYPE_UNKNOWN;
        private long mDataSize = -1;

        public Builder(String name) {
            mName = name;
        }

        public Builder setPageCount(int pageCount) {
            mPageCount = pageCount;
            return this;
        }

        public Builder setContentType(int contentType) {
            mContentType = contentType;
            return this;
        }

        @Deprecated
        public PrintDocumentInfo build() {
            return new PrintDocumentInfo(this);
        }
    }
}
