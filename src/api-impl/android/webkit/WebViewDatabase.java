/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebViewDatabase: the per-profile form/history/credential store.
 * AOSP declares it abstract with a private concrete adapter behind
 * getInstance(Context); the fork mirrors that shape. WebKitGTK 6.0
 * exposes no form-data or credential store through its C API, so
 * the has/get queries report empty and the setters/clears are
 * recorded no-ops - Android's answers for a fresh profile
 * (recorded, not faked, D26; the deprecated WebKit1 surface keeps
 * the same answers).
 */
package android.webkit;

import android.content.Context;

public abstract class WebViewDatabase {

    /* Concrete adapter AOSP keeps private; same role here. */
    private static class Adapter extends WebViewDatabase {
        private String mHttpAuthUsername;
        private String mHttpAuthPassword;
        private String mHttpAuthHost;
        private String mHttpAuthRealm;

        @Override
        @Deprecated
        public void clearFormData() {
        }

        @Override
        @Deprecated
        public void clearUsernamePassword() {
            mHttpAuthUsername = null;
            mHttpAuthPassword = null;
        }

        @Override
        public void clearHttpAuthUsernamePassword() {
            mHttpAuthUsername = null;
            mHttpAuthPassword = null;
            mHttpAuthHost = null;
            mHttpAuthRealm = null;
        }

        @Override
        @Deprecated
        public boolean hasFormData() {
            return false; /* no form store (D26) */
        }

        @Override
        @Deprecated
        public boolean hasUsernamePassword() {
            return hasHttpAuthUsernamePassword();
        }

        @Override
        public boolean hasHttpAuthUsernamePassword() {
            return mHttpAuthUsername != null;
        }

        @Override
        @android.annotation.Nullable
        public String[] getHttpAuthUsernamePassword(String host, String realm) {
            if (mHttpAuthUsername != null
                    && host.equals(mHttpAuthHost) && realm.equals(mHttpAuthRealm)) {
                return new String[] { mHttpAuthUsername, mHttpAuthPassword };
            }
            return null;
        }

        @Override
        public void setHttpAuthUsernamePassword(String host, String realm,
                String username, String password) {
            mHttpAuthHost = host;
            mHttpAuthRealm = realm;
            mHttpAuthUsername = username;
            mHttpAuthPassword = password;
        }
    }

    private static WebViewDatabase sInstance;

    /* AOSP's public constructor is deprecated (use getInstance()). */
    @Deprecated
    public WebViewDatabase() {
    }

    public static synchronized WebViewDatabase getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new Adapter();
        }
        return sInstance;
    }

    @Deprecated
    public abstract void clearFormData();

    @Deprecated
    public abstract void clearUsernamePassword();

    public abstract void clearHttpAuthUsernamePassword();

    @Deprecated
    public abstract boolean hasFormData();

    @Deprecated
    public abstract boolean hasUsernamePassword();

    public abstract boolean hasHttpAuthUsernamePassword();

    @android.annotation.Nullable
    public abstract String[] getHttpAuthUsernamePassword(String host, String realm);

    public abstract void setHttpAuthUsernamePassword(String host, String realm,
            String username, String password);
}
