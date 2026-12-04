/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * PrintAttributes: the requested print configuration (media size,
 * margins, resolution, colour mode, duplex) with the nested
 * Builder/Margins/MediaSize/Resolution classes and AOSP's full
 * MediaSize constant table (ISO A/B/C, JIS B, NA_* - mils from
 * the ISO 216 / ANSI dimension tables, as in Android). The fork's
 * print subsystem is the WebView adapter hook only; these are
 * plain value holders with no fork deviation.
 */
package android.print;

import android.os.Parcel;
import android.os.Parcelable;

public final class PrintAttributes implements Parcelable {

    public static final int COLOR_MODE_MONOCHROME = 1;
    public static final int COLOR_MODE_COLOR = 2;

    public static final int DUPLEX_MODE_NONE = 1;
    public static final int DUPLEX_MODE_LONG_EDGE = 2;
    public static final int DUPLEX_MODE_SHORT_EDGE = 4;

    private final MediaSize mMediaSize;
    private final Margins mMinMargins;
    private final Resolution mResolution;
    private final int mColorMode;
    private final int mDuplexMode;

    PrintAttributes(Builder builder) {
        mMediaSize = builder.mMediaSize;
        mMinMargins = builder.mMinMargins;
        mResolution = builder.mResolution;
        mColorMode = builder.mColorMode;
        mDuplexMode = builder.mDuplexMode;
    }

    PrintAttributes(Parcel source) {
        mMediaSize = source.readInt() != 0 ? new MediaSize(source) : null;
        mMinMargins = source.readInt() != 0 ? new Margins(source) : null;
        mResolution = source.readInt() != 0 ? new Resolution(source) : null;
        mColorMode = source.readInt();
        mDuplexMode = source.readInt();
    }

    public MediaSize getMediaSize() {
        return mMediaSize;
    }

    public Margins getMinMargins() {
        return mMinMargins;
    }

    public Resolution getResolution() {
        return mResolution;
    }

    public int getColorMode() {
        return mColorMode;
    }

    public int getDuplexMode() {
        return mDuplexMode;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(mMediaSize != null ? 1 : 0);
        if (mMediaSize != null) {
            out.writeString(mMediaSize.mId);
            out.writeString(mMediaSize.mLabel);
            out.writeInt(mMediaSize.mWidthMils);
            out.writeInt(mMediaSize.mHeightMils);
        }
        out.writeInt(mMinMargins != null ? 1 : 0);
        if (mMinMargins != null) {
            out.writeInt(mMinMargins.mLeft);
            out.writeInt(mMinMargins.mTop);
            out.writeInt(mMinMargins.mRight);
            out.writeInt(mMinMargins.mBottom);
        }
        out.writeInt(mResolution != null ? 1 : 0);
        if (mResolution != null) {
            out.writeString(mResolution.mId);
            out.writeString(mResolution.mLabel);
            out.writeInt(mResolution.mWidthDotsPerInch);
            out.writeInt(mResolution.mHeightDotsPerInch);
        }
        out.writeInt(mColorMode);
        out.writeInt(mDuplexMode);
    }

    public static final Parcelable.Creator<PrintAttributes> CREATOR =
            new Parcelable.Creator<PrintAttributes>() {
        @Override
        public PrintAttributes createFromParcel(Parcel in) {
            return new PrintAttributes(in);
        }

        @Override
        public PrintAttributes[] newArray(int size) {
            return new PrintAttributes[size];
        }
    };

    public static final class Margins implements Parcelable {

        public static final Margins NO_MARGINS = new Margins(0, 0, 0, 0);

        private final int mLeft;
        private final int mTop;
        private final int mRight;
        private final int mBottom;

        public Margins(int left, int top, int right, int bottom) {
            mLeft = left;
            mTop = top;
            mRight = right;
            mBottom = bottom;
        }

        Margins(Parcel source) {
            mLeft = source.readInt();
            mTop = source.readInt();
            mRight = source.readInt();
            mBottom = source.readInt();
        }

        public int getLeftMils() {
            return mLeft;
        }

        public int getTopMils() {
            return mTop;
        }

        public int getRightMils() {
            return mRight;
        }

        public int getBottomMils() {
            return mBottom;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel out, int flags) {
            out.writeInt(mLeft);
            out.writeInt(mTop);
            out.writeInt(mRight);
            out.writeInt(mBottom);
        }

        public static final Parcelable.Creator<Margins> CREATOR =
                new Parcelable.Creator<Margins>() {
            @Override
            public Margins createFromParcel(Parcel in) {
                return new Margins(in);
            }

            @Override
            public Margins[] newArray(int size) {
                return new Margins[size];
            }
        };
    }

    public static final class MediaSize implements Parcelable {

        /* ISO 216 series (mils: mm * 1000 / 25.4), A/B/C and the
         * JIS B variants, plus the NA_* ANSI sizes - same table
         * values as AOSP's PrintAttributes.MediaSize. */
        public static final MediaSize ISO_A0 = new MediaSize("A0", "ISO A0", 33110, 46811);
        public static final MediaSize ISO_A1 = new MediaSize("A1", "ISO A1", 23346, 33110);
        public static final MediaSize ISO_A10 = new MediaSize("A10", "ISO A10", 2835, 4016);
        public static final MediaSize ISO_A2 = new MediaSize("A2", "ISO A2", 16535, 23346);
        public static final MediaSize ISO_A3 = new MediaSize("A3", "ISO A3", 11693, 16535);
        public static final MediaSize ISO_A4 = new MediaSize("A4", "ISO A4", 8268, 11693);
        public static final MediaSize ISO_A5 = new MediaSize("A5", "ISO A5", 5827, 8268);
        public static final MediaSize ISO_A6 = new MediaSize("A6", "ISO A6", 4016, 5827);
        public static final MediaSize ISO_A7 = new MediaSize("A7", "ISO A7", 2835, 4016);
        public static final MediaSize ISO_A8 = new MediaSize("A8", "ISO A8", 2008, 2835);
        public static final MediaSize ISO_A9 = new MediaSize("A9", "ISO A9", 1417, 2008);
        public static final MediaSize ISO_B0 = new MediaSize("B0", "ISO B0", 39370, 55669);
        public static final MediaSize ISO_B1 = new MediaSize("B1", "ISO B1", 27874, 39370);
        public static final MediaSize ISO_B10 = new MediaSize("B10", "ISO B10", 3937, 5567);
        public static final MediaSize ISO_B2 = new MediaSize("B2", "ISO B2", 19843, 27874);
        public static final MediaSize ISO_B3 = new MediaSize("B3", "ISO B3", 13937, 19843);
        public static final MediaSize ISO_B4 = new MediaSize("B4", "ISO B4", 9843, 13937);
        public static final MediaSize ISO_B5 = new MediaSize("B5", "ISO B5", 6929, 9843);
        public static final MediaSize ISO_B6 = new MediaSize("B6", "ISO B6", 4921, 6929);
        public static final MediaSize ISO_B7 = new MediaSize("B7", "ISO B7", 3465, 4921);
        public static final MediaSize ISO_B8 = new MediaSize("B8", "ISO B8", 2480, 3465);
        public static final MediaSize ISO_B9 = new MediaSize("B9", "ISO B9", 1732, 2480);
        public static final MediaSize ISO_C0 = new MediaSize("C0", "ISO C0", 36850, 52008);
        public static final MediaSize ISO_C1 = new MediaSize("C1", "ISO C1", 25984, 36850);
        public static final MediaSize ISO_C10 = new MediaSize("C10", "ISO C10", 2992, 4252);
        public static final MediaSize ISO_C2 = new MediaSize("C2", "ISO C2", 18307, 25984);
        public static final MediaSize ISO_C3 = new MediaSize("C3", "ISO C3", 12953, 18307);
        public static final MediaSize ISO_C4 = new MediaSize("C4", "ISO C4", 9055, 12953);
        public static final MediaSize ISO_C5 = new MediaSize("C5", "ISO C5", 6380, 9055);
        public static final MediaSize ISO_C6 = new MediaSize("C6", "ISO C6", 4488, 6380);
        public static final MediaSize ISO_C7 = new MediaSize("C7", "ISO C7", 3189, 4488);
        public static final MediaSize ISO_C8 = new MediaSize("C8", "ISO C8", 2205, 3189);
        public static final MediaSize ISO_C9 = new MediaSize("C9", "ISO C9", 1594, 2205);
        public static final MediaSize JIS_B0 = new MediaSize("JIS_B0", "JIS B0", 39370, 55669);
        public static final MediaSize JIS_B1 = new MediaSize("JIS_B1", "JIS B1", 27874, 39370);
        public static final MediaSize JIS_B10 = new MediaSize("JIS_B10", "JIS B10", 3937, 5567);
        public static final MediaSize JIS_B2 = new MediaSize("JIS_B2", "JIS B2", 19843, 27874);
        public static final MediaSize JIS_B3 = new MediaSize("JIS_B3", "JIS B3", 13937, 19843);
        public static final MediaSize JIS_B4 = new MediaSize("JIS_B4", "JIS B4", 9843, 13937);
        public static final MediaSize JIS_B5 = new MediaSize("JIS_B5", "JIS B5", 6929, 9843);
        public static final MediaSize JIS_B6 = new MediaSize("JIS_B6", "JIS B6", 4921, 6929);
        public static final MediaSize JIS_B7 = new MediaSize("JIS_B7", "JIS B7", 3465, 4921);
        public static final MediaSize JIS_B8 = new MediaSize("JIS_B8", "JIS B8", 2480, 3465);
        public static final MediaSize JIS_B9 = new MediaSize("JIS_B9", "JIS B9", 1732, 2480);
        public static final MediaSize JIS_EXEC = new MediaSize("JIS_EXEC", "JIS Exec", 6543, 9059);
        public static final MediaSize NA_ARCH_E = new MediaSize("NA_ARCH_E", "Arch E", 36000, 48000);
        public static final MediaSize NA_ARCH_D = new MediaSize("NA_ARCH_D", "Arch D", 24000, 36000);
        public static final MediaSize NA_ARCH_C = new MediaSize("NA_ARCH_C", "Arch C", 18000, 24000);
        public static final MediaSize NA_ARCH_B = new MediaSize("NA_ARCH_B", "Arch B", 12000, 18000);
        public static final MediaSize NA_ARCH_A = new MediaSize("NA_ARCH_A", "Arch A", 9000, 12000);
        public static final MediaSize NA_TABLOID = new MediaSize("NA_TABLOID", "Tabloid", 11000, 17000);
        public static final MediaSize NA_LEDGER = new MediaSize("NA_LEDGER", "Ledger", 17000, 11000);
        public static final MediaSize NA_STATEMENT = new MediaSize("NA_STATEMENT", "Statement", 5500, 8500);
        public static final MediaSize NA_LEGAL = new MediaSize("NA_LEGAL", "Legal", 8500, 14000);
        public static final MediaSize NA_LETTER = new MediaSize("NA_LETTER", "Letter", 8500, 11000);
        public static final MediaSize NA_LETTER_JIS = new MediaSize("NA_LETTER_JIS", "JIS Letter", 8500, 11000);
        public static final MediaSize NA_EXECUTIVE = new MediaSize("NA_EXECUTIVE", "Executive", 7250, 10500);
        public static final MediaSize NA_EXECUTIVE_JIS = new MediaSize("NA_EXECUTIVE_JIS", "JIS Executive", 7250, 10500);
        public static final MediaSize NA_MONARCH = new MediaSize("NA_MONARCH", "Monarch", 2750, 10000);
        public static final MediaSize NA_COMMUNITY_2 = new MediaSize("NA_COMMUNITY_2", "Community 2", 2750, 10500);
        public static final MediaSize NA_A4 = new MediaSize("NA_A4", "A4", 8268, 11693);
        public static final MediaSize NA_ANSI_A = new MediaSize("NA_ANSI_A", "ANSI A", 8500, 11000);
        public static final MediaSize NA_ANSI_B = new MediaSize("NA_ANSI_B", "ANSI B", 11000, 17000);
        public static final MediaSize NA_ANSI_C = new MediaSize("NA_ANSI_C", "ANSI C", 17000, 22000);
        public static final MediaSize NA_ANSI_D = new MediaSize("NA_ANSI_D", "ANSI D", 22000, 34000);
        public static final MediaSize NA_ANSI_E = new MediaSize("NA_ANSI_E", "ANSI E", 34000, 44000);

        private final String mId;
        private final String mLabel;
        private final int mWidthMils;
        private final int mHeightMils;

        public MediaSize(String id, String label, int widthMils, int heightMils) {
            mId = id;
            mLabel = label;
            mWidthMils = widthMils;
            mHeightMils = heightMils;
        }

        MediaSize(Parcel source) {
            mId = source.readString();
            mLabel = source.readString();
            mWidthMils = source.readInt();
            mHeightMils = source.readInt();
        }

        public String getId() {
            return mId;
        }

        /* AOSP resolves the localized label via the PackageManager;
         * the id/label pair here is the fixed table above, so the
         * stored label is returned directly (no localization data). */
        public String getLabel(android.content.pm.PackageManager pm) {
            return mLabel;
        }

        public int getWidthMils() {
            return mWidthMils;
        }

        public int getHeightMils() {
            return mHeightMils;
        }

        public boolean isPortrait() {
            return mWidthMils <= mHeightMils;
        }

        public MediaSize asLandscape() {
            return isPortrait() ? new MediaSize(mId, mLabel, mHeightMils, mWidthMils) : this;
        }

        public MediaSize asPortrait() {
            return isPortrait() ? this : new MediaSize(mId, mLabel, mHeightMils, mWidthMils);
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel out, int flags) {
            out.writeString(mId);
            out.writeString(mLabel);
            out.writeInt(mWidthMils);
            out.writeInt(mHeightMils);
        }

        public static final Parcelable.Creator<MediaSize> CREATOR =
                new Parcelable.Creator<MediaSize>() {
            @Override
            public MediaSize createFromParcel(Parcel in) {
                return new MediaSize(in);
            }

            @Override
            public MediaSize[] newArray(int size) {
                return new MediaSize[size];
            }
        };
    }

    public static final class Resolution implements Parcelable {

        private final String mId;
        private final String mLabel;
        private final int mWidthDotsPerInch;
        private final int mHeightDotsPerInch;

        public Resolution(String id, String label, int widthDotsPerInch,
                int heightDotsPerInch) {
            mId = id;
            mLabel = label;
            mWidthDotsPerInch = widthDotsPerInch;
            mHeightDotsPerInch = heightDotsPerInch;
        }

        Resolution(Parcel source) {
            mId = source.readString();
            mLabel = source.readString();
            mWidthDotsPerInch = source.readInt();
            mHeightDotsPerInch = source.readInt();
        }

        public String getId() {
            return mId;
        }

        public String getLabel(android.content.pm.PackageManager pm) {
            return mLabel;
        }

        public int getWidthDotsPerInch() {
            return mWidthDotsPerInch;
        }

        public int getHeightDotsPerInch() {
            return mHeightDotsPerInch;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel out, int flags) {
            out.writeString(mId);
            out.writeString(mLabel);
            out.writeInt(mWidthDotsPerInch);
            out.writeInt(mHeightDotsPerInch);
        }

        public static final Parcelable.Creator<Resolution> CREATOR =
                new Parcelable.Creator<Resolution>() {
            @Override
            public Resolution createFromParcel(Parcel in) {
                return new Resolution(in);
            }

            @Override
            public Resolution[] newArray(int size) {
                return new Resolution[size];
            }
        };
    }

    public static final class Builder {
        private MediaSize mMediaSize;
        private Margins mMinMargins;
        private Resolution mResolution;
        private int mColorMode;
        private int mDuplexMode;

        public Builder() {
        }

        public Builder(PrintAttributes attributes) {
            mMediaSize = attributes.mMediaSize;
            mMinMargins = attributes.mMinMargins;
            mResolution = attributes.mResolution;
            mColorMode = attributes.mColorMode;
            mDuplexMode = attributes.mDuplexMode;
        }

        public Builder setMediaSize(MediaSize mediaSize) {
            mMediaSize = mediaSize;
            return this;
        }

        public Builder setMinMargins(Margins margins) {
            mMinMargins = margins;
            return this;
        }

        public Builder setResolution(Resolution resolution) {
            mResolution = resolution;
            return this;
        }

        public Builder setColorMode(int colorMode) {
            mColorMode = colorMode;
            return this;
        }

        public Builder setDuplexMode(int duplexMode) {
            mDuplexMode = duplexMode;
            return this;
        }

        public PrintAttributes build() {
            return new PrintAttributes(this);
        }
    }
}
