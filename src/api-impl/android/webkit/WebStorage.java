/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebStorage: the DOM-storage/database quota manager. Same surface as
 * Android's android.webkit.WebStorage: the process singleton
 * getInstance(), deleteAllData/deleteOrigin/setQuotaForOrigin, the
 * ValueCallback queries, and the nested Origin and deprecated
 * QuotaUpdater types (QuotaUpdater is a WebChromeClient
 * .onExceededDatabaseQuota parameter, so it must exist for that
 * class to compile).
 * Deviation: WebKitGTK 6.0 exposes no per-origin quota/usage store
 * through its C API, so getQuotaForOrigin/getUsageForOrigin deliver
 * 0 and getOrigins an empty map - Android's answers when storage is
 * empty; the values are not faked. deleteOrigin/setQuotaForOrigin
 * are recorded no-ops (D26), deleteAllData included until a JNI
 * binding for webkit_web_context_clear_cache lands.
 */
package android.webkit;

import java.util.HashMap;
import java.util.Map;

public class WebStorage {

    /* Per-origin usage record handed to getOrigins' ValueCallback. */
    public static class Origin {
        private final String mOrigin;
        private final long mUsage;
        private final long mQuota;

        /* AOSP's constructor is package-private. */
        Origin(String origin, long usage, long quota) {
            mOrigin = origin;
            mUsage = usage;
            mQuota = quota;
        }

        public String getOrigin() {
            return mOrigin;
        }

        public long getUsage() {
            return mUsage;
        }

        public long getQuota() {
            return mQuota;
        }
    }

    /* Deprecated AOSP quota-answer interface (onExceededDatabaseQuota). */
    @Deprecated
    public static interface QuotaUpdater {
        @Deprecated
        void updateQuota(long targetBytes);
    }

    private static final WebStorage sInstance = new WebStorage();

    /* AOSP's constructor is package-private (only getInstance()). */
    WebStorage() {
    }

    public static WebStorage getInstance() {
        return sInstance;
    }

    public void deleteOrigin(String origin) {
        /* No per-origin delete in the WebKitGTK 6.0 C API (D26). */
    }

    public void getQuotaForOrigin(String origin, ValueCallback<Long> callback) {
        if (callback != null) {
            callback.onReceiveValue(Long.valueOf(0)); /* no quota store (D26) */
        }
    }

    public void getUsageForOrigin(String origin, ValueCallback<Long> callback) {
        if (callback != null) {
            callback.onReceiveValue(Long.valueOf(0)); /* no usage store (D26) */
        }
    }

    public void getOrigins(ValueCallback<Map> callback) {
        if (callback != null) {
            callback.onReceiveValue(new HashMap<String, Origin>()); /* empty (D26) */
        }
    }

    @Deprecated
    public void setQuotaForOrigin(String origin, long quota) {
        /* No per-origin quota in WebKitGTK 6.0 (D26). */
    }

    public void deleteAllData() {
        /* WebKitGTK's storage lives in the network process; the fork
         * has no JNI binding for webkit_web_context_clear_cache yet,
         * so this clears nothing - recorded, not faked (D26). */
    }
}
