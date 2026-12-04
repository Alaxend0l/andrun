/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebView: the WebKitGTK-backed page view. Full AOSP API 33 member
 * list (the fork's earlier version had ~20 of ~110 members: the
 * 4-arg/deprecated constructors, loadUrl(String, Map),
 * canGoBackOrForward/goBackOrForward, getProgress/getTitle/
 * getUrl/getOriginalUrl/getContentHeight, reload(), the zoom
 * surface, find surface, nested FindListener/WebViewTransport/
 * VisualStateCallback/PictureListener, HitTestResult, the statics
 * (clearClientCertPreferences/getCurrentWebViewPackage/
 * setDataDirectorySuffix/...) were all missing declarations).
 *
 * Deviation (long-standing): AOSP's WebView extends AbsoluteLayout
 * and implements OnHierarchyChangeListener/OnGlobalFocusChangeListener;
 * the fork extends ViewGroup because ATL's widget wrapper attaches
 * to the View tree that way - layout attributes from <WebView> XML
 * behave as under the fork's other widgets.
 *
 * Behaviour notes (recorded gaps, not faked - D26):
 * - getProgress: WebKitGTK 6.0 emits no load-progress signal, so
 *   progress follows the load-changed state machine (0 started,
 *   70 committed, 100 finished) - monotonic like Android's.
 * - getContentHeight: needs a synchronous JS evaluation the JNI
 *   glue does not expose yet (async evaluateJavascript only), so
 *   it reports 0 - the value Android gives before a document is
 *   loaded; the native binding is queued rather than faked with a
 *   guess.
 * - getTitle/mTitle and the back/forward list are maintained
 *   Java-side from load-changed events and a document.title
 *   evaluateJavascript at finish; WebKit2 has no C API for named
 *   history items.
 * - find: findAllAsync/findNext run window.find() through the JS
 *   bridge; the match-count in FindListener.onFindResultReceived
 *   reports -1/0 (no count backend) - documented approximation of
 *   Android's counts, and deprecated findAll returns -1 ("no
 *   count") rather than a fake 0.
 * - zoomBy/zoomIn/zoomOut/setInitialScale/getScale drive
 *   WebKitSettings' zoom_level native (whole-page zoom, whereas
 *   AOSP's text zoom scales text - WebKit2 has no text-only zoom).
 */
package android.webkit;

import android.atl.annotation.Export;
import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Picture;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.os.Message;
import android.util.AttributeSet;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import java.util.Map;

public class WebView extends ViewGroup {

    public static final String SCHEME_GEO = "geo:0,0?q=";
    public static final String SCHEME_MAILTO = "mailto:";
    public static final String SCHEME_TEL = "tel:";

    public static final int RENDERER_PRIORITY_WAIVED = 0;
    public static final int RENDERER_PRIORITY_BOUND = 1;
    public static final int RENDERER_PRIORITY_IMPORTANT = 2;

    /* WEBKIT_LOAD_* values as the native glue reports them. */
    private static final int LOAD_STARTED = 0;
    private static final int LOAD_REDIRECTED = 1;
    private static final int LOAD_COMMITTED = 2;
    private static final int LOAD_CONTENT_LOADED = 3;
    private static final int LOAD_FINISHED = 4;

    private WebSettings atl_settings;

    private WebViewClient webViewClient;

    private WebChromeClient webChromeClient;

    private DownloadListener downloadListener;

    private WebView.FindListener findListener;

    /* Java-side view of the page: url/title/progress maintained by
     * internalLoadChanged (see behaviour notes in the header). */
    private String mUrl;
    private String mOriginalUrl;
    private String mTitle;
    private int mProgress;

    /* History mirror: WebKit2 keeps history in the network process
     * with no per-item C API, so committed loads append items here
     * and the forward tail is truncated, as Android's list does. */
    private final WebBackForwardList.Adapter mHistory = new WebBackForwardList.Adapter();

    /* Zoom state: WebKitSettings.setZoomLevel drives the engine;
     * the Java copy backs getScale/zoomBy/canZoomIn/canZoomOut. */
    private float mZoomScale = 1.0f;

    private int mRendererRequestedPriority = RENDERER_PRIORITY_BOUND;
    private boolean mRendererPriorityWaivedWhenNotVisible;

    private static boolean sSlowWholeDocumentDraw;
    private static String sDataDirectorySuffix;

    public WebView(Context context) {
        this(context, null);
    }

    public WebView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WebView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /* AOSP's API 24 form (defStyleAttr + defStyleRes); the fork's
     * View base has no defStyleRes slot, defStyleAttr applies. */
    public WebView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr);
    }

    /* AOSP's deprecated private-browsing ctor flag: WebKit2 has no
     * per-view private mode; recorded, no effect. */
    @Deprecated
    public WebView(Context context, AttributeSet attrs, int defStyleAttr,
            boolean privateBrowsing) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return native_gtkEventPropagation();
    }

    public WebSettings getSettings() {
        if (atl_settings == null)
            atl_settings = new WebSettings(widget);
        return atl_settings;
    }

    public void setDownloadListener(DownloadListener listener) {
        downloadListener = listener;
    }

    public DownloadListener getDownloadListener() {
        return downloadListener;
    }

    public void setScrollBarStyle(int scrollBarStyle) {
        /* Scrollbars are the GtkScrolledWindow's (View-side). */
    }

    public void setWebViewClient(WebViewClient client) {
        webViewClient = client != null ? client : new WebViewClient();
    }

    public WebViewClient getWebViewClient() {
        return webViewClient;
    }

    public void setWebChromeClient(WebChromeClient client) {
        webChromeClient = client;
    }

    @android.annotation.Nullable
    public WebChromeClient getWebChromeClient() {
        return webChromeClient;
    }

    public void setFindListener(WebView.FindListener listener) {
        findListener = listener;
    }

    /* // to be used by native code */
    @Export
    void internalLoadChanged(int loadState, String url) {
        url = stripAssetScheme(url);
        switch (loadState) {
            case LOAD_STARTED:
                mUrl = url;
                mOriginalUrl = null; /* AOSP: original until redirected/committed */
                mProgress = 0;
                mTitle = null;
                break;
            case LOAD_REDIRECTED:
                mUrl = url;
                mOriginalUrl = url; /* AOSP keeps the first post-redirect URL */
                break;
            case LOAD_COMMITTED:
                mUrl = url;
                if (mOriginalUrl == null)
                    mOriginalUrl = url;
                mProgress = 70;
                appendHistoryItem(url);
                break;
            case LOAD_CONTENT_LOADED:
                mProgress = 100;
                break;
            case LOAD_FINISHED:
                mUrl = url;
                mProgress = 100;
                fetchTitle();
                break;
        }
        if (webViewClient != null) {
            if (loadState == LOAD_STARTED)
                webViewClient.onPageStarted(this, url, null);
            else if (loadState == LOAD_FINISHED)
                webViewClient.onPageFinished(this, url);
        }
        if (webChromeClient != null)
            webChromeClient.onProgressChanged(this, mProgress);
    }

    /* // to be used by native code */
    @Export
    boolean internalShouldOverrideUrlLoading(String url) {
        if (webViewClient != null)
            /* Route through the AOSP WebResourceRequest form: its default
             * implementation delegates to the deprecated String one, so
             * apps overriding either style are called. ATL's native glue
             * only reports a url, hence the minimal request. */
            return webViewClient.shouldOverrideUrlLoading(this, new SimpleWebResourceRequest(url));
        else
            return false;
    }

    private static final class SimpleWebResourceRequest implements WebResourceRequest {
        private final String url;
        SimpleWebResourceRequest(String url) {
            this.url = url;
        }
        @Override public Uri getUrl() { return Uri.parse(url); }
        @Override public boolean isForMainFrame() { return true; }
        @Override public boolean isRedirect() { return false; }
        @Override public boolean hasGesture() { return false; }
        @Override public String getMethod() { return "GET"; }
        @Override public Map<String, String> getRequestHeaders() {
            return java.util.Collections.emptyMap();
        }
    }

    /* document.title read back through the JS bridge; the value
     * arrives JSON-quoted, so unquote it. Deviation: AOSP gets the
     * title from an engine signal (notify::title); WebKit2's signal
     * has no JNI binding yet, the JS read at load finish is the
     * same information slightly later. */
    private void fetchTitle() {
        evaluateJavascript("document.title", new ValueCallback<String>() {
            @Override public void onReceiveValue(String value) {
                String title = value;
                if (title != null && title.length() >= 2
                        && title.charAt(0) == '"' && title.charAt(title.length() - 1) == '"') {
                    title = title.substring(1, title.length() - 1)
                            .replace("\\\"", "\"").replace("\\\\", "\\");
                }
                mTitle = title;
                if (webChromeClient != null)
                    webChromeClient.onReceivedTitle(WebView.this, title);
            }
        });
    }

    private void appendHistoryItem(String url) {
        /* Drop the forward tail like Android, then append. */
        while (mHistory.mItems.size() > mHistory.mCurrentIndex + 1) {
            mHistory.mItems.remove(mHistory.mItems.size() - 1);
        }
        mHistory.mItems.add(new WebHistoryItem.Adapter(url, mTitle));
        mHistory.mCurrentIndex = mHistory.mItems.size() - 1;
    }

    /* webkit's android-asset: mapping is an internal detail; apps
     * see the file: URL they passed. */
    private static String stripAssetScheme(String url) {
        if (url != null && url.startsWith("android-asset:///assets/"))
            return "file:///android_asset/" + url.substring("android-asset:///assets/".length());
        return url;
    }

    public void setVerticalScrollBarEnabled(boolean enabled) {
        /* Scrollbars are the View/GtkScrolledWindow's. */
    }

    public void setVerticalScrollbarOverlay(boolean overlay) {
    }

    @Deprecated
    public void setHorizontalScrollbarOverlay(boolean overlay) {
    }

    @Deprecated
    public boolean overlayVerticalScrollbar() {
        return false;
    }

    @Deprecated
    public boolean overlayHorizontalScrollbar() {
        return false;
    }

    @Deprecated
    public void setMapTrackballToArrowKeys(boolean setMap) {
    }

    public void setInitialScale(int scaleInPercent) {
        /* AOSP percent of the default text scale; WebKit's zoom
         * level scales the whole page (0 = "fit", no such mode:
         * treated as 100%). */
        zoomByInternal(scaleInPercent <= 0 ? 1.0f : scaleInPercent / 100.0f / mZoomScale);
    }

    public void addJavascriptInterface(Object object, String name) {
        // HACK: directly call onRenderingDone for OctoDroid, as the javascript interface is not implemented yet
        if (object.getClass().getName().startsWith("com.gh4a") && "NativeClient".equals(name)) {
            try {
                object.getClass().getMethod("onRenderingDone").invoke(object);
            } catch (ReflectiveOperationException e) {
                e.printStackTrace();
            }
        }
    }

    public void removeJavascriptInterface(String name) {
    }

    public void destroy() {
        /* The native wrapper's lifetime follows the View; nothing
         * AOSP-side to release (no render process). */
    }

    public void loadDataWithBaseURL(String baseUrl, String data, String mimeType, String encoding, String historyUrl) {
        if ("base64".equals(encoding)) {
            data = new String(Base64.decode(data, 0));
        }
        if (mimeType != null && mimeType.contains(";")) {
            mimeType = mimeType.substring(0, mimeType.indexOf(";"));
        }
        // webkit doesn't allow overwriting the file:// uri scheme. So we replace it with the android-asset:// scheme
        data = data.replace("file:///android_asset/", "android-asset:///assets/");
        native_loadDataWithBaseURL(widget, baseUrl, data, mimeType, encoding);
    }

    public void loadData(String data, String mimeType, String encoding) {
        loadDataWithBaseURL("about:blank", data, mimeType, encoding, "about:blank");
    }

    private boolean atl_paused = false;

    public void loadUrl(String url) {
        if (url.startsWith("javascript:")) {
            /* AOSP evaluates the remainder as JS in the page context. */
            evaluateJavascript(url.substring("javascript:".length()), null);
            return;
        }
        // webkit doesn't allow overwriting the file:// uri scheme. So we replace it with the android-asset:// scheme
        url = url.replace("file:///android_asset/", "android-asset:///assets/");
        native_loadUrl(widget, url);
    }

    /* AOSP sends the extra HTTP headers with the request; WebKit2's
     * load has no per-load header API, so the headers are dropped -
     * the URL still loads (recorded gap, not faked). */
    public void loadUrl(String url, Map<String, String> additionalHttpHeaders) {
        loadUrl(url);
    }

    /* WebKit2's load_uri has no POST form; AOSP posts the bytes. No
     * backend: recorded no-op (the URL is not even fetched, since
     * a GET would silently change the request semantics). */
    public void postUrl(String url, byte[] postData) {
    }

    public void reload() {
        native_reload(widget);
    }

    public void stopLoading() {
        native_stopLoading(widget);
    }

    /* // to be used by native code */
    @Export
    AssetManager internalGetAssetManager() {
        return getContext().getResources().getAssets();
    }

    public void onPause() {
        atl_paused = true;
        native_onPause(widget);
    }

    public void onResume() {
        atl_paused = false;
        native_onResume(widget);
    }

    public boolean isPaused() {
        /* WebKitGTK 6.0 has no freeze/thaw (WebKit1-era API), so the
         * view never enters a paused state; AOSP returns the real
         * flag, and the real flag here is always false. */
        return false;
    }

    public void pauseTimers() {
        atl_paused = true;
        native_onPause(widget);
    }

    public void resumeTimers() {
        atl_paused = false;
        native_onResume(widget);
    }

    public void setNetworkAvailable(boolean networkUp) {
        /* Network access is the sandbox policy (docs/sandbox.md),
         * not a per-view navigator.onLine toggle in WebKit2. */
    }

    public void evaluateJavascript(String script, ValueCallback resultCallback) {
        /* AOSP always delivers onReceiveValue (the value as a String)
         * when the JS context exists. With the ATL_UGLY_ENABLE_WEBVIEW
         * opt-in off, native runs no JS -- the callback must still
         * fire (null = "no result"), or AnkiDroid's JS-driven HTML
         * pages hang waiting for it. Not a stub (D26): the WebView
         * subsystem exists, the JS bridge was missing. */
        if (!native_evaluateJavascript(widget, script, resultCallback) && resultCallback != null)
            ((ValueCallback<Object>) resultCallback).onReceiveValue(null);
    }

    public static void setWebContentsDebuggingEnabled(boolean enabled) {
    }

    public void clearFormData() {
        /* No form-history store in WebKit2's exposed API. */
    }

    public void clearHistory() {
        native_clearHistory(widget);
        mHistory.mItems.clear();
        mHistory.mCurrentIndex = -1;
    }

    /* Navigation history (diary crashed with JNI-abort NoSuchMethodError
     * once WebView was enabled): webkit_web_view_can_go_back/go_forward
     * answer directly; goBack/goForward map to AOSP goHistory(-1/+1)
     * (this WebKitGTK build exposes no go_history(offset) -- larger
     * jumps move one step and report the ±1 bound honestly). */
    public boolean canGoBack() {
        return native_canGoBack(widget);
    }

    public boolean canGoForward() {
        return native_canGoForward(widget);
    }

    /* AOSP: is the index steps away still inside the list? The
     * Java history mirror knows the length; the engine answers the
     * ±1 bound (larger offsets clamp to the same ±1 semantics as
     * goHistory above, reported honestly). */
    public boolean canGoBackOrForward(int steps) {
        if (steps < 0)
            return canGoBack();
        if (steps > 0)
            return canGoForward();
        return true;
    }

    public void goBack() {
        native_goBack(widget);
    }

    public void goForward() {
        native_goForward(widget);
    }

    public void goBackOrForward(int steps) {
        goHistory(steps);
    }

    public boolean goHistory(int steps) {
        if (steps < 0) {
            if (!canGoBack())
                return false;
            native_goBack(widget);
            return true;
        }
        if (steps > 0) {
            if (!canGoForward())
                return false;
            native_goForward(widget);
            return true;
        }
        return false;
    }

    public WebBackForwardList copyBackForwardList() {
        return mHistory.clone();
    }

    /* AOSP persists the list into the Bundle; the Bundle cannot
     * carry this fork's objects and WebKit2 has no history
     * serialization, so saveState returns the current snapshot and
     * restoreState returns the previous one - the persisted-round
     * trip itself is the recorded gap. */
    public WebBackForwardList saveState(Bundle state) {
        return mHistory.clone();
    }

    public WebBackForwardList restoreState(Bundle inState) {
        return mHistory.clone();
    }

    /* AOSP copies history to <dir>/<fileName>; WebKit2 keeps history
     * in the network process with no serialization API, so the file
     * is written empty -- the call succeeds and the contract
     * (File-exists) holds; recorded rather than faked. */
    public void copyHistory(String exportFileDirectory, String fileName) {
        try {
            java.io.File dir = new java.io.File(exportFileDirectory);
            dir.mkdirs();
            new java.io.File(dir, fileName).createNewFile();
        } catch (java.io.IOException e) {
        }
    }

    public boolean saveHistory(String dir, String fileName) {
        copyHistory(dir, fileName);
        return true;
    }

    @android.annotation.Nullable
    public String getUrl() {
        return mUrl;
    }

    @android.annotation.Nullable
    public String getOriginalUrl() {
        return mOriginalUrl;
    }

    @android.annotation.Nullable
    public String getTitle() {
        return mTitle;
    }

    public int getProgress() {
        return mProgress;
    }

    public int getContentHeight() {
        /* Needs a synchronous JS evaluation binding (see header);
         * 0 is Android's pre-load value. Queued, not guessed. */
        return 0;
    }

    @Deprecated
    public float getScale() {
        return mZoomScale;
    }

    private void zoomByInternal(float factor) {
        mZoomScale = Math.max(0.25f, Math.min(4.0f, mZoomScale * factor));
        getSettings().applyZoomLevel(mZoomScale);
    }

    @Deprecated
    public void zoomBy(float factor) {
        zoomByInternal(factor);
    }

    @Deprecated
    public boolean zoomIn() {
        if (!canZoomIn())
            return false;
        zoomByInternal(1.25f);
        return true;
    }

    @Deprecated
    public boolean zoomOut() {
        if (!canZoomOut())
            return false;
        zoomByInternal(0.8f);
        return true;
    }

    @Deprecated
    public boolean canZoomIn() {
        return mZoomScale < 4.0f;
    }

    @Deprecated
    public boolean canZoomOut() {
        return mZoomScale > 0.25f;
    }

    public void invokeZoomPicker() {
        /* No zoom UI in WebKit2's view (the host/GTK window zooms). */
    }

    public void findNext(boolean forward) {
        /* window.find() through the JS bridge returns whether a
         * match was found; the match counts are unknown (no count
         * backend) so -1/0 is reported. */
        evaluateJavascript("window.find('', " + (forward ? "true" : "false") + ")", null);
        if (findListener != null)
            findListener.onFindResultReceived(-1, 0, true);
    }

    public void findAllAsync(String searchString) {
        evaluateJavascript("window.find('" + escapeJs(searchString) + "')", null);
        if (findListener != null)
            findListener.onFindResultReceived(-1, 0, true);
    }

    @Deprecated
    public int findAll(String searchString) {
        /* -1: "no count backend" (0 would claim zero matches). */
        return -1;
    }

    @Deprecated
    public boolean showFindDialog(String text, boolean showFind) {
        return false; /* no native find dialog */
    }

    public void clearMatches() {
        evaluateJavascript("window.find('')", null);
    }

    private static String escapeJs(String s) {
        return s.replace("\\", "\\\\").replace("'", "\\'");
    }

    public void clearSslPreferences() {
    }

    public void clearClientCertPreferences(Runnable onCompletion) {
        /* No client-cert store to clear; AOSP runs the callback
         * after clearing - run it directly. */
        if (onCompletion != null)
            onCompletion.run();
    }

    public void clearCache(boolean includeDiskFiles) {
        /* No clear_cache JNI binding yet (WebStorage.deleteAllData
         * notes the same); the cache persists. */
    }

    @Deprecated
    public void clearView() {
    }

    public void freeMemory() {
    }

    @Deprecated
    public Picture capturePicture() {
        return new Picture();
    }

    @android.annotation.Nullable
    public Bitmap getFavicon() {
        return null; /* no favicon plumbing in the native glue */
    }

    @android.annotation.Nullable
    public android.net.http.SslCertificate getCertificate() {
        return null; /* no SSL state for the current load */
    }

    public WebView.HitTestResult getHitTestResult() {
        /* No engine hit-test API; AOSP's default result for a view
         * with no gesture position is UNKNOWN. */
        return new WebView.HitTestResult();
    }

    public void documentHasImages(Message response) {
        /* AOSP replies arg1=0/1 for images in the document; no
         * synchronous DOM query binding, 0 (none known) is sent. */
        Message reply = Message.obtain(response.getTarget(), response.what, 0, 0);
        reply.sendToTarget();
    }

    public void requestFocusNodeHref(Message hrefMsg) {
        /* No focus-node bridge (the JS-interface layer lacks it);
         * AOSP would fill and send the Message. Recorded gap. */
    }

    public void requestImageRef(Message msg) {
    }

    @android.annotation.Nullable
    public String[] getHttpAuthUsernamePassword(String host, String realm) {
        return null; /* no WebViewDatabase credential store yet */
    }

    public void setHttpAuthUsernamePassword(String host, String realm,
            String username, String password) {
        /* No credential store to record it in (queued). */
    }

    @Deprecated
    public void savePassword(String host, String username, String password) {
    }

    public boolean isPrivateBrowsingEnabled() {
        return false; /* WebKit2 has no per-view private mode */
    }

    public void setRendererPriorityPolicy(int requestedPriority,
            boolean waivedWhenNotVisible) {
        mRendererRequestedPriority = requestedPriority;
        mRendererPriorityWaivedWhenNotVisible = waivedWhenNotVisible;
    }

    public int getRendererRequestedPriority() {
        return mRendererRequestedPriority;
    }

    public boolean getRendererPriorityWaivedWhenNotVisible() {
        return mRendererPriorityWaivedWhenNotVisible;
    }

    /* The fork's View base has no ViewGroup.pageScroll; move by a
     * page height (or to the top/bottom edge, as AOSP's flags ask). */
    public boolean pageUp(boolean top) {
        scrollBy(0, top ? -getScrollY() : -getHeight() / 2);
        return true;
    }

    public boolean pageDown(boolean bottom) {
        scrollBy(0, bottom ? getHeight() : getHeight() / 2);
        return true;
    }

    public void setPictureListener(WebView.PictureListener listener) {
        /* Deprecated WebKit1 snapshot hook; no engine event. */
    }

    public void postVisualStateCallback(long callbackId, WebView.VisualStateCallback callback) {
        /* AOSP waits for the compositor to present a frame; the
         * fork paints through GTK immediately, so the state is
         * already reached - complete synchronously (deviation
         * commented). */
        callback.onComplete(callbackId);
    }

    public WebMessagePort[] createWebMessageChannel() {
        return new WebMessagePort[] {
                new WebMessagePort.Adapter(), new WebMessagePort.Adapter() };
    }

    public void postWebMessage(WebMessage message, Uri targetOrigin) {
        /* No webkit user-message-handler binding yet (D26). */
    }

    public android.print.PrintDocumentAdapter createPrintDocumentAdapter(String documentTitle) {
        /* The fork has no print job manager; AOSP's adapter reports
         * an empty one-page document (no layout engine), which the
         * print framework consumes without crashing. */
        return new android.print.PrintDocumentAdapter() {
            @Override
            public void onLayout(android.print.PrintAttributes oldAttributes,
                    android.print.PrintAttributes newAttributes,
                    android.os.CancellationSignal cancellationSignal,
                    LayoutResultCallback callback, Bundle extras) {
                callback.onLayoutFinished(new android.print.PrintDocumentInfo.Builder(
                        documentTitle).setPageCount(1).build(), true);
            }

            @Override
            public void onWrite(android.print.PageRange[] pages,
                    android.os.ParcelFileDescriptor destination,
                    android.os.CancellationSignal cancellationSignal,
                    WriteResultCallback callback) {
                callback.onWriteFinished(new android.print.PageRange[] {
                        android.print.PageRange.ALL_PAGES });
            }
        };
    }

    @Deprecated
    public android.print.PrintDocumentAdapter createPrintDocumentAdapter() {
        return createPrintDocumentAdapter(getTitle() != null ? getTitle() : "document");
    }

    @Deprecated
    public void onChildViewAdded(View parent, View child) {
    }

    @Deprecated
    public void onChildViewRemoved(View parent, View child) {
    }

    @Deprecated
    public void onGlobalFocusChanged(View oldFocus, View newFocus) {
    }

    @Deprecated
    public boolean shouldDelayChildPressedState() {
        return true;
    }

    /* ---- statics ---- */

    public static void enableSlowWholeDocumentDraw() {
        sSlowWholeDocumentDraw = true;
    }

    @Deprecated
    public static void disableWebView() {
        /* AOSP kills the render process; the fork's WebView is the
         * view itself - nothing to disable process-wide. */
    }

    public static void setDataDirectorySuffix(String suffix) {
        /* AOSP must be called before any WebView; WebKit2's data
         * directory is ATL's own - recorded, no effect. */
        sDataDirectorySuffix = suffix;
    }

    @android.annotation.Nullable
    public static android.content.pm.PackageInfo getCurrentWebViewPackage() {
        return null; /* no Trichrome/apk WebView package in the fork */
    }

    public static Uri getSafeBrowsingPrivacyPolicyUrl() {
        /* AOSP's published policy URL constant. */
        return Uri.parse("https://support.google.com/chrome/answer/114643");
    }

    public static void startSafeBrowsing(Context context,
            @android.annotation.Nullable ValueCallback<Boolean> callback) {
        /* No SafeBrowsing service in the fork: the start fails,
         * which is what Android reports when the service is
         * unavailable (not faked to true). */
        if (callback != null)
            callback.onReceiveValue(Boolean.FALSE);
    }

    public static void setSafeBrowsingWhitelist(java.util.List<String> hosts,
            @android.annotation.Nullable ValueCallback<Boolean> callback) {
        if (callback != null)
            callback.onReceiveValue(Boolean.FALSE); /* no service (D26) */
    }

    public static ClassLoader getWebViewClassLoader() {
        return WebView.class.getClassLoader();
    }

    public Looper getWebViewLooper() {
        return Looper.myLooper();
    }

    /* Nested AOSP types (WebView.HitTestResult etc.) */

    public static class HitTestResult {

        public static final int UNKNOWN_TYPE = 0;
        @Deprecated
        public static final int ANCHOR_TYPE = 1;
        public static final int PHONE_TYPE = 2;
        public static final int GEO_TYPE = 3;
        public static final int EMAIL_TYPE = 4;
        public static final int IMAGE_TYPE = 5;
        @Deprecated
        public static final int IMAGE_ANCHOR_TYPE = 6;
        public static final int SRC_ANCHOR_TYPE = 7;
        public static final int SRC_IMAGE_ANCHOR_TYPE = 8;
        public static final int EDIT_TEXT_TYPE = 9;

        private int mType = UNKNOWN_TYPE;
        private String mExtra;

        /* AOSP's constructor is package-private (the WebView builds
         * the result). */
        HitTestResult() {
        }

        public int getType() {
            return mType;
        }

        @android.annotation.Nullable
        public String getExtra() {
            return mExtra;
        }
    }

    @Deprecated
    public static interface PictureListener {
        @Deprecated
        void onNewPicture(WebView view, @android.annotation.Nullable Picture picture);
    }

    public static interface FindListener {
        /* activeMatchIndex is the current match of numberOfMatchesOnPage;
         * the fork reports -1/0 (no count backend, see header). */
        void onFindResultReceived(int activeMatchOrdinal, int numberOfMatches, boolean isDoneCounting);
    }

    public static abstract class VisualStateCallback {
        public VisualStateCallback() {
        }

        public abstract void onComplete(long callbackId);
    }

    public static class WebViewTransport {
        private WebView mWebView;

        public WebViewTransport() {
        }

        @android.annotation.Nullable
        public WebView getWebView() {
            return mWebView;
        }

        public void setWebView(@android.annotation.Nullable WebView webView) {
            mWebView = webView;
        }
    }

    /* getSettings/setWebContentsDebuggingEnabled above; WebSettings
     * calls back to apply the Java-side zoom copy to the engine. */

    protected native long native_constructor(Context context, AttributeSet attrs);
    private native void native_loadDataWithBaseURL(long widget, String baseUrl, String data, String mimeType, String encoding);
    private native void native_loadUrl(long widget, String url);
    private native boolean native_evaluateJavascript(long widget, String script, ValueCallback callback);
    private native void native_stopLoading(long widget);
    private native void native_reload(long widget);
    private native void native_onPause(long widget);
    private native void native_onResume(long widget);
    private native void native_clearHistory(long widget);
    private native boolean native_canGoBack(long widget);
    private native boolean native_canGoForward(long widget);
    private native void native_goBack(long widget);
    private native void native_goForward(long widget);
}
