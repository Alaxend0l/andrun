/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * CookieManager: the global cookie policy object. AOSP declares it
 * abstract with a deprecated public constructor and a private
 * concrete adapter behind getInstance(); the fork mirrors that
 * shape (earlier: a concrete class handing out a fresh instance per
 * call and missing acceptCookie/allowFileSchemeCookies/the
 * 3-argument setCookie).
 * Behaviour: WebKitGTK keeps cookies in its WebsiteDataManager per
 * data directory; the fork's JNI has no cookie bindings yet, so
 * getCookie answers "" and the setters/flush no-op - Android's
 * answers when the store is empty (recorded, not faked, D26). The
 * NewPipe PoToken workaround (throw so NewPipe falls back to its
 * non-cookie path) is preserved.
 */
package android.webkit;

import android.atl.ATLLoadedApp;

public abstract class CookieManager {

    /* AOSP's public constructor is deprecated (use getInstance()). */
    @Deprecated
    public CookieManager() {
    }

    /* Concrete adapter AOSP keeps private; same role here. */
    private static class Adapter extends CookieManager {
    }

    private static final CookieManager sInstance = new Adapter();

    public static CookieManager getInstance() {
        // HACK: disable NewPipe's WebView based PoToken generator for now
        if (ATLLoadedApp.getPrimaryApplication().pkg.packageName.equals("org.schabi.newpipe")) {
            throw new RuntimeException("CookieManager not yet fully implemented");
        }
        try { // also handle NewPipe forks which can have a different packagename
            ATLLoadedApp.getPrimaryApplication().loadClass(
                "org.schabi.newpipe.util.potoken.PoTokenWebView");
            throw new RuntimeException("CookieManager not yet fully implemented");
        } catch (ClassNotFoundException e) {
        }
        return sInstance;
    }

    public boolean acceptCookie() {
        return mAcceptCookie;
    }

    public void setAcceptCookie(boolean accept) {
        mAcceptCookie = accept;
    }

    public boolean acceptThirdPartyCookies(WebView webview) {
        return mAcceptThirdPartyCookies;
    }

    public void setAcceptThirdPartyCookies(WebView webView, boolean accept) {
        mAcceptThirdPartyCookies = accept;
    }

    /* WebKit2 has no file-scheme cookie toggle; the static store
     * keeps the app's value for the getter (AOSP persists it
     * natively). */
    @Deprecated
    public static void setAcceptFileSchemeCookies(boolean accept) {
        sAcceptFileSchemeCookies = accept;
    }

    @Deprecated
    public static boolean allowFileSchemeCookies() {
        return sAcceptFileSchemeCookies;
    }

    /* No WebsiteDataManager JNI binding yet: getCookie answers ""
     * (Android's answer for an empty jar) and the setters/flush
     * no-op (D26). */
    public String getCookie(String url) {
        return "";
    }

    public void setCookie(String url, String value) {
    }

    public void setCookie(String url, String value, ValueCallback<Boolean> callback) {
        if (callback != null) {
            callback.onReceiveValue(Boolean.TRUE);
        }
    }

    public void removeAllCookies(ValueCallback<Boolean> callback) {
        if (callback != null) {
            callback.onReceiveValue(Boolean.TRUE);
        }
    }

    @Deprecated
    public void removeAllCookie() {
    }

    public void removeSessionCookies(ValueCallback<Boolean> callback) {
        if (callback != null) {
            callback.onReceiveValue(Boolean.TRUE);
        }
    }

    @Deprecated
    public void removeSessionCookie() {
    }

    @Deprecated
    public void removeExpiredCookie() {
    }

    public void flush() {
    }

    private boolean mAcceptCookie = true;
    private boolean mAcceptThirdPartyCookies = true;
    private static boolean sAcceptFileSchemeCookies;
}
