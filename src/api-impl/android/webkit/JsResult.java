/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * JsResult: the dialog decision handle AOSP passes to
 * WebChromeClient.onJsAlert/onJsConfirm/onJsBeforeUnload. AOSP marks
 * cancel()/confirm() final (apps must not intercept them) and keeps
 * the constructor package-private (the WebView creates it); AOSP's
 * bodies call into the native WebView, the fork records the decision
 * on package-private state for the WebView glue - same observable
 * effect: the JS call resolves or is cancelled.
 */
package android.webkit;

public class JsResult {

    /* AOSP's constructor is package-private. */
    JsResult() {
    }

    public final void cancel() {
        mCancelled = true;
        mResolved = true;
    }

    public final void confirm() {
        mConfirmed = true;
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

    boolean isConfirmed() {
        return mConfirmed;
    }

    private boolean mResolved;
    private boolean mCancelled;
    private boolean mConfirmed;
}
