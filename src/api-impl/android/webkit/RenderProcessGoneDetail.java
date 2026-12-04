/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * RenderProcessGoneDetail: describes why WebViewClient
 * .onRenderProcessGone fired. AOSP declares it abstract (its
 * multi-process WebView builds the concrete object natively); the
 * fork has no render-process model to crash, but the class must
 * exist with the full surface for apps that override the callback
 * (D27) - the WebView glue would supply the concrete subclass if a
 * WebKitGTK process termination is ever detected.
 */
package android.webkit;

public abstract class RenderProcessGoneDetail {

    @Deprecated
    public RenderProcessGoneDetail() {
    }

    public abstract boolean didCrash();

    public abstract int rendererPriorityAtExit();
}
