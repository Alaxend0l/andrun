/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebViewClient: the navigation/error callback surface apps
 * implement. Full AOSP API 33 member list (the fork's earlier 4-member
 * version made every other override a NoSuchMethodError-free no-op
 * that never fired; the constants were absent for switch statements).
 * Defaults follow AOSP behaviour exactly: the API 24
 * shouldOverrideUrlLoading delegates to the deprecated String form,
 * onTooManyRedirects delegates to onFormResubmission,
 * onReceivedSslError cancels, shouldInterceptRequest returns null,
 * onRenderProcessGone returns false (kill the process). The native
 * WebView glue decides which callbacks it can actually fire: page
 * start/finish and URL overrides are wired through
 * src/api-impl-jni/widgets/android_webkit_WebView.c; callbacks
 * WebKitGTK 6.0 cannot report yet (icons, visited-history updates,
 * render-process death) stay silent like Android's when the event
 * does not occur - the declarations and constants exist so app code
 * compiles and overrides are kept.
 */
package android.webkit;

import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Message;
import android.view.KeyEvent;

public class WebViewClient {

    public static final int ERROR_UNKNOWN = -1;
    public static final int ERROR_HOST_LOOKUP = -2;
    public static final int ERROR_UNSUPPORTED_AUTH_SCHEME = -3;
    public static final int ERROR_AUTHENTICATION = -4;
    public static final int ERROR_PROXY_AUTHENTICATION = -5;
    public static final int ERROR_CONNECT = -6;
    public static final int ERROR_IO = -7;
    public static final int ERROR_TIMEOUT = -8;
    public static final int ERROR_REDIRECT_LOOP = -9;
    public static final int ERROR_UNSUPPORTED_SCHEME = -10;
    public static final int ERROR_FAILED_SSL_HANDSHAKE = -11;
    public static final int ERROR_BAD_URL = -12;
    public static final int ERROR_FILE = -13;
    public static final int ERROR_FILE_NOT_FOUND = -14;
    public static final int ERROR_TOO_MANY_REQUESTS = -15;
    public static final int ERROR_UNSAFE_RESOURCE = -16;

    public static final int SAFE_BROWSING_THREAT_UNKNOWN = 0;
    public static final int SAFE_BROWSING_THREAT_MALWARE = 1;
    public static final int SAFE_BROWSING_THREAT_PHISHING = 2;
    public static final int SAFE_BROWSING_THREAT_UNWANTED_SOFTWARE = 3;
    public static final int SAFE_BROWSING_THREAT_BILLING = 4;

    /* AOSP API 24 form; the default delegates to the deprecated
     * String version so existing overrides keep working. */
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        return shouldOverrideUrlLoading(view, request.getUrl().toString());
    }

    /* AOSP deprecated String form, kept (apps still override it). */
    @Deprecated
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        return false; // continue loading the URL
    }

    /* AOSP API 24 form; null means "no interception" and the WebView
     * loads the URL itself. */
    @android.annotation.Nullable
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        return null;
    }

    @Deprecated
    @android.annotation.Nullable
    public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
        return null;
    }

    /* favicon is null while ATL's WebKit glue has no favicon
     * plumbing - Android also passes null until an icon is known. */
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
    }

    public void onPageFinished(WebView view, String url) {
    }

    /* API 27 marker that the page's content is becoming visible. */
    public void onPageCommitVisible(WebView view, String url) {
    }

    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
    }

    @Deprecated
    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
    }

    /* API 23: non-2xx HTTP status for a main-frame or sub-resource
     * load. */
    public void onReceivedHttpError(WebView view, WebResourceRequest request,
            WebResourceResponse errorResponse) {
    }

    /* AOSP's default rejects the certificate (the load fails); apps
     * override to proceed(). */
    public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
        handler.cancel();
    }

    public void onReceivedHttpAuthRequest(WebView view, HttpAuthHandler handler,
            String host, String realm) {
    }

    /* AOSP default: the request is ignored (the WebView cancels it
     * natively). */
    public void onReceivedClientCertRequest(WebView view, ClientCertRequest request) {
    }

    /* API 31 login-prompt helper callback; the fork's WebView does
     * not parse login forms, so it never fires. */
    public void onReceivedLoginRequest(WebView view, String realm,
            @android.annotation.Nullable String account, String args) {
    }

    public void onScaleChanged(WebView view, float oldScale, float newScale) {
    }

    public void onUnhandledKeyEvent(WebView view, KeyEvent event) {
    }

    public boolean shouldOverrideKeyEvent(WebView view, KeyEvent event) {
        return false;
    }

    public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
    }

    public void onFormResubmission(WebView view, Message dontResend, Message resend) {
    }

    /* AOSP's deprecated redirect-overflow callback delegates to
     * onFormResubmission with the same Messages. */
    @Deprecated
    public void onTooManyRedirects(WebView view, Message cancelMsg, Message restartMsg) {
        onFormResubmission(view, cancelMsg, restartMsg);
    }

    /* API 26: false (AOSP default) kills the app process when the
     * render process dies; the fork has no render process, so the
     * callback only exists for apps that compile against it. */
    public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
        return false;
    }

    /* API 27 SafeBrowsing verdict; the fork has no SafeBrowsing
     * service, so the callback never fires. */
    public void onSafeBrowsingHit(WebView view, WebResourceRequest request,
            int threatType, SafeBrowsingResponse callback) {
    }
}
