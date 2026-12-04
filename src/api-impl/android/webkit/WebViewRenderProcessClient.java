/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebViewRenderProcessClient: the unresponsive/responsive render
 * process callbacks (API 26). AOSP declares it abstract with a
 * public constructor; the fork mirrors the surface exactly.
 * WebKitGTK's web-process responsiveness is not surfaced through
 * the C API, so the callbacks never fire - the class exists so
 * WebView.setWebViewRenderProcessClient callers compile and their
 * overrides survive (missing event source, recorded, D26).
 */
package android.webkit;

public abstract class WebViewRenderProcessClient {

    public WebViewRenderProcessClient() {
    }

    public abstract void onRenderProcessUnresponsive(
            @android.annotation.NonNull WebView view,
            @android.annotation.Nullable WebViewRenderProcess process);

    public abstract void onRenderProcessResponsive(
            @android.annotation.NonNull WebView view,
            @android.annotation.Nullable WebViewRenderProcess process);
}
