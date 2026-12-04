/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * HttpAuthHandler: the credential handle AOSP passes to
 * WebViewClient.onReceivedHttpAuthRequest. Like AOSP it extends
 * Handler; AOSP's methods forward to the native WebView, the fork
 * records the response on the object for the WebView glue.
 * useHttpAuthUsernamePassword() reports whether the WebView may be
 * answered from WebViewDatabase's stored credentials - the fork has
 * no WebViewDatabase credential store yet (queued), so it returns
 * false, which is also Android's answer when nothing was stored.
 */
package android.webkit;

import android.os.Handler;

public class HttpAuthHandler extends Handler {

    /* AOSP's constructor is package-private (the WebView creates it). */
    HttpAuthHandler() {
    }

    public void proceed(String username, String password) {
        mUsername = username;
        mPassword = password;
        mResolved = true;
    }

    public void cancel() {
        mCancelled = true;
        mResolved = true;
    }

    public boolean useHttpAuthUsernamePassword() {
        return false; /* no WebViewDatabase credential store (D26) */
    }

    /* Package-private view for the WebView glue; not in AOSP's public
     * surface (AOSP keeps this state native-side). */
    boolean isResolved() {
        return mResolved;
    }

    boolean isCancelled() {
        return mCancelled;
    }

    String getUsername() {
        return mUsername;
    }

    String getPassword() {
        return mPassword;
    }

    private boolean mResolved;
    private boolean mCancelled;
    private String mUsername;
    private String mPassword;
}
