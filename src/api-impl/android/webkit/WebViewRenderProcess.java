/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebViewRenderProcess: the handle of the WebView's render process
 * (API 26 multi-process WebView). AOSP declares it abstract with
 * the concrete object built by the native WebView; the fork's
 * WebKitGTK 6.0 runs the web process without an app-visible
 * handle, so no instance is ever handed out and terminate() exists
 * for apps that type against it (missing subsystem surface,
 * recorded, D26).
 */
package android.webkit;

public abstract class WebViewRenderProcess {

    public WebViewRenderProcess() {
    }

    /* AOSP kills the render process (the WebView then reports
     * onRenderProcessGone); the fork has no app-visible process to
     * signal, so the concrete Adapter never receives this - the
     * declaration completes the public surface (D27). */
    public abstract boolean terminate();
}
