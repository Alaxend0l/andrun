/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebResourceError: the error object of the API 23 form of
 * WebViewClient.onReceivedError. AOSP declares it abstract (the
 * WebView implementation supplies the concrete subclass natively),
 * so the fork mirrors the abstract public surface exactly.
 */
package android.webkit;

public abstract class WebResourceError {

    /* AOSP's constructor is package-private. */
    WebResourceError() {
    }

    public abstract int getErrorCode();

    public abstract CharSequence getDescription();
}
