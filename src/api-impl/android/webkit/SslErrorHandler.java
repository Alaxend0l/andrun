/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * SslErrorHandler: the decision handle AOSP passes to
 * WebViewClient.onReceivedSslError. Like AOSP it extends Handler (apps
 * may post the proceed()/cancel() call to another thread); AOSP's
 * bodies forward to the native WebView, the fork records the decision
 * on the object so the WebView glue can read it - same observable
 * effect: the page continues (proceed) or the load fails (cancel).
 */
package android.webkit;

import android.os.Handler;

public class SslErrorHandler extends Handler {

    /* AOSP's constructor is package-private (the WebView creates it). */
    SslErrorHandler() {
    }

    public void proceed() {
        mProceed = true;
        mResolved = true;
    }

    public void cancel() {
        mCancelled = true;
        mResolved = true;
    }

    /* Package-private view for the WebView glue; not in AOSP's public
     * surface (AOSP keeps this state native-side). */
    boolean isResolved() {
        return mResolved;
    }

    boolean isCancelled() {
        return mCancelled;
    }

    private boolean mResolved;
    private boolean mProceed;
    private boolean mCancelled;
}
