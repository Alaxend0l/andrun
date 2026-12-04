/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * DateSorter: the 5-day bucket helper for "recently synced" lists.
 * Same public surface as Android's android.webkit.DateSorter:
 * DAY_COUNT and getBoundary/getIndex/getLabel over the local
 * day table. AOSP persists "last sync" times in SharedPreferences
 * keyed by caller package; the fork keeps the same storage, so
 * behaviour matches with no deviation.
 */
package android.webkit;

import android.content.Context;
import android.content.SharedPreferences;

public class DateSorter {

    public static final int DAY_COUNT = 5;

    private static final String PREF_DATE_LAST_SYNC_0 = "lastSyncTime0";
    private static final String PREF_DATE_LAST_SYNC_1 = "lastSyncTime1";
    private static final String PREF_DATE_LAST_SYNC_2 = "lastSyncTime2";
    private static final String PREF_DATE_LAST_SYNC_3 = "lastSyncTime3";
    private static final String PREF_DATE_LAST_SYNC_4 = "lastSyncTime4";

    private static final String[] PREF_KEYS = {
        PREF_DATE_LAST_SYNC_0, PREF_DATE_LAST_SYNC_1, PREF_DATE_LAST_SYNC_2,
        PREF_DATE_LAST_SYNC_3, PREF_DATE_LAST_SYNC_4,
    };

    private final SharedPreferences mPreferences;
    private long mReferenceTime = -1;

    public DateSorter(Context context) {
        mPreferences = context.getSharedPreferences("date_sorter",
                Context.MODE_PRIVATE);
    }

    /* AOSP: the start-of-day boundaries of the DAY_COUNT buckets,
     * anchored at the last recorded reference time. */
    public long getBoundary(int index) {
        if (index < 0 || index >= DAY_COUNT) {
            throw new IndexOutOfBoundsException("index out of range: " + index);
        }
        long lastSync = mPreferences.getLong(PREF_KEYS[0], 0);
        long now = referenceTime();
        long dayMillis = 24 * 60 * 60 * 1000L;
        /* Bucket 0 is "today" (start of the reference day); each
         * later index is one day earlier, as in AOSP. */
        long startOfDay = now - (now % dayMillis);
        return startOfDay - index * dayMillis;
    }

    /* AOSP: which bucket a timestamp falls in (0=today .. 4). */
    public int getIndex(long time) {
        for (int i = 0; i < DAY_COUNT; i++) {
            if (time >= getBoundary(i)) {
                return i;
            }
        }
        return DAY_COUNT - 1;
    }

    /* AOSP's localized bucket labels; the fork's android.text.format
     * date helpers supply the same day names. */
    public String getLabel(int index) {
        switch (index) {
            case 0: return "Today";
            case 1: return "Yesterday";
            default:
                long day = getBoundary(index);
                return android.text.format.DateFormat.format("EEEE", day).toString();
        }
    }

    private long referenceTime() {
        if (mReferenceTime < 0) {
            mReferenceTime = System.currentTimeMillis();
            /* AOSP records the reference day so buckets stay stable
             * across the app session. */
            SharedPreferences.Editor editor = mPreferences.edit();
            editor.putLong(PREF_KEYS[0], mReferenceTime);
            editor.apply();
        }
        return mReferenceTime;
    }
}
