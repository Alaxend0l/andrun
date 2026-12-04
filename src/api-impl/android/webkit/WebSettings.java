/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebSettings: the WebView settings object. Full AOSP API 33 member
 * list (the fork's earlier version had the setters apps call but no
 * getters - apps reading getJavaScriptEnabled() hit a missing
 * declaration - and none of the LOAD_ / MENU_ITEM_ / MIXED_CONTENT_
 * constants apps switch over).
 *
 * WebSettings lives on the WebView's WebKitSettings object:
 * native_webview_get_settings returns the pointer (0 when the
 * WebView ran without the ATL_UGLY_ENABLE_WEBVIEW opt-in, in which
 * case every native call no-ops - the View fallback has no
 * settings). AOSP setters that map 1:1 to a WebKitSettings property
 * stay wired to the existing natives (found hunting silent stubs
 * for AnkiDroid's HTML pages, 2026-12-03). The Java-side cache
 * backs the get/set pairs: AOSP getters return the value the app
 * set (or Android's default), which the WebKit2 pointer cannot
 * answer for settings it has no property for. Setters with no
 * WebKit2 toggle remain documented no-ops on the engine (D26):
 * WebKit2's multiprocess model always enables DOM storage,
 * databases and the app cache, and has no password or form-data
 * stores to toggle - the cache still records the app's value so
 * the getter reflects it, exactly as Android's WebView answers.
 */
package android.webkit;

public class WebSettings {

    public static enum LayoutAlgorithm {
        NORMAL,
        @Deprecated
        NARROW_COLUMNS,
        @Deprecated
        SINGLE_COLUMN,
        TEXT_AUTOSIZING,
    }

    public static enum RenderPriority {
        HIGH,
        NORMAL,
        LOW,
    }

    public static enum PluginState {
        ON,
        OFF,
        ON_DEMAND,
    }

    public static enum ZoomDensity {
        CLOSE,
        MEDIUM,
        FAR,
    }

    @Deprecated
    public static enum TextSize {
        SMALLER,
        NORMAL,
        LARGER,
        LARGEST,
    }

    public static final int LOAD_DEFAULT = -1;
    @Deprecated
    public static final int LOAD_NORMAL = 0;
    public static final int LOAD_CACHE_ELSE_NETWORK = 1;
    public static final int LOAD_NO_CACHE = 2;
    public static final int LOAD_CACHE_ONLY = 3;

    public static final int MIXED_CONTENT_ALWAYS_ALLOW = 0;
    public static final int MIXED_CONTENT_NEVER_ALLOW = 1;
    public static final int MIXED_CONTENT_COMPATIBILITY_MODE = 2;

    public static final int MENU_ITEM_NONE = 0;
    public static final int MENU_ITEM_SHARE = 1;
    public static final int MENU_ITEM_WEB_SEARCH = 2;
    public static final int MENU_ITEM_PROCESS_TEXT = 4;

    @Deprecated
    public static final int FORCE_DARK_OFF = 0;
    @Deprecated
    public static final int FORCE_DARK_AUTO = 1;
    @Deprecated
    public static final int FORCE_DARK_ON = 2;

    private final long webview;

    /* AOSP's constructor is public (the abstract base); the fork's
     * glue keeps the package-private (long) form. webview 0 means no
     * native settings object (View fallback): natives no-op. */
    public WebSettings() {
        this(0);
    }

    WebSettings(long webview) {
        this.webview = webview;
    }

    /* AOSP derives the default UA from the WebKit version; WebKitGTK's
     * own default UA already identifies the engine, and the fork's
     * "GDPR VIOLATION" placeholder made every page see a joke UA.
     * native returns webkit_web_view_get_settings()'s
     * user_agent_string (WebView.java's default_user_agent helper). */
    public static String getDefaultUserAgent(android.content.Context context) {
        return default_user_agent();
    }

    private static native String default_user_agent();

    /* Java-side values, initialized to Android's documented
     * defaults; the get/set pairs read/write these, and the
     * setters additionally drive the WebKitSettings native where
     * one exists. */
    private boolean mJavaScriptEnabled;
    private boolean mJavaScriptCanOpenWindowsAutomatically;
    private boolean mLoadsImagesAutomatically = true;
    private boolean mMediaPlaybackRequiresUserGesture = true;
    private boolean mAllowFileAccess = true;
    private boolean mAllowContentAccess = true;
    private boolean mAllowFileAccessFromFileURLs;
    private boolean mAllowUniversalAccessFromFileURLs;
    private boolean mBlockNetworkImage;
    private boolean mBlockNetworkLoads;
    private boolean mBuiltInZoomControls;
    private boolean mDisplayZoomControls = true;
    private boolean mDomStorageEnabled;
    private boolean mDatabaseEnabled;
    private boolean mLoadWithOverviewMode;
    private boolean mUseWideViewPort;
    private boolean mSupportZoom = true;
    private boolean mSupportMultipleWindows;
    private boolean mOffscreenPreRaster;
    private boolean mSafeBrowsingEnabled;
    private boolean mGeolocationEnabled = true;
    private boolean mAlgorithmicDarkeningAllowed;
    private int mCacheMode = LOAD_DEFAULT;
    private int mMixedContentMode = MIXED_CONTENT_COMPATIBILITY_MODE;
    private int mDefaultFontSize = 16;
    private int mDefaultFixedFontSize = 13;
    private int mMinimumFontSize;
    private int mMinimumLogicalFontSize = 8;
    private int mTextZoom = 100;
    private int mDisabledActionModeMenuItems = MENU_ITEM_NONE;
    private int mForceDark = FORCE_DARK_AUTO;
    private String mStandardFontFamily = "sans-serif";
    private String mSansSerifFontFamily = "sans-serif";
    private String mSerifFontFamily = "serif";
    private String mCursiveFontFamily = "cursive";
    private String mFantasyFontFamily = "fantasy";
    private String mFixedFontFamily = "monospace";
    private String mDefaultTextEncodingName = "utf-8";
    private String mDatabasePath;
    private String mGeolocationDatabasePath;
    private String mAppCachePath;
    private boolean mAppCacheEnabled;
    private long mAppCacheMaxSize;
    private boolean mSavePassword = true;
    private boolean mSaveFormData = true;
    private boolean mLightTouchEnabled;
    private boolean mEnableSmoothTransition = true;
    private boolean mNeedInitialFocus = true;
    private LayoutAlgorithm mLayoutAlgorithm = LayoutAlgorithm.NORMAL;
    private PluginState mPluginState = PluginState.ON_DEMAND;
    private ZoomDensity mDefaultZoom = ZoomDensity.CLOSE;

    public String getUserAgentString() {
        return native_get_user_agent_string(webview);
    }

    public void setUserAgentString(String userAgentString) {
        native_set_user_agent_string(webview, userAgentString);
    }

    /* No WebKit2 toggle for window.open policy (navigation policy
     * decisions handle it); the cache records the app's value. */
    public void setSupportMultipleWindows(boolean supportMultipleWindows) {
        mSupportMultipleWindows = supportMultipleWindows;
    }

    @Deprecated
    public boolean supportMultipleWindows() {
        return mSupportMultipleWindows;
    }

    public void setJavaScriptEnabled(boolean javaScriptEnabled) {
        mJavaScriptEnabled = javaScriptEnabled;
        native_set_enable_javascript(webview, javaScriptEnabled);
    }

    public boolean getJavaScriptEnabled() {
        return mJavaScriptEnabled;
    }

    /* WebKit2 keeps no password store the app can toggle. */
    @Deprecated
    public void setSavePassword(boolean savePassword) {
        mSavePassword = savePassword;
    }

    @Deprecated
    public boolean getSavePassword() {
        return mSavePassword;
    }

    /* Geolocation is the ATL_UGLY_ENABLE_LOCATION opt-in
     * (Context.getSystemService), not a per-view setting; the cache
     * records the app's value. */
    public void setGeolocationEnabled(boolean enabled) {
        mGeolocationEnabled = enabled;
    }

    /* WebKit2's cache is managed by the network process; AOSP's
     * MODE_* constants have no per-view equivalent (clearCache()
     * clears it). The cache records the app's value. */
    public void setCacheMode(int dummy) {
        mCacheMode = dummy;
    }

    public int getCacheMode() {
        return mCacheMode;
    }

    /* WebKit2 always uses its own layout algorithm. */
    public void setLayoutAlgorithm(LayoutAlgorithm layoutAlgorithm) {
        mLayoutAlgorithm = layoutAlgorithm;
    } /* WebKit2 has no layout-algorithm enum */

    public LayoutAlgorithm getLayoutAlgorithm() {
        return mLayoutAlgorithm;
    }

    /* file:// access policy is enforced by the android-asset scheme
     * registration and the sandbox, not a WebKitSettings flag. */
    /* WebKit2 loads file:// URLs unconditionally and has no
     * enable-write-access toggle in this build; documented no-op on
     * the engine, cached for the getter. */
    public void setAllowFileAccess(boolean allowFileAccess) {
        mAllowFileAccess = allowFileAccess;
    }

    public boolean getAllowFileAccess() {
        return mAllowFileAccess;
    }

    /* WebKitGTK has no built-in zoom-control UI; pinch zoom is
     * always available (setInitialScale/setZoomLevel drive it). */
    /* Zoom is the host/GTK UI's, not the view's (zoom_level still
     * works); no built-in-controls property in WebKit2. */
    public void setBuiltInZoomControls(boolean builtInZoomControls) {
        mBuiltInZoomControls = builtInZoomControls;
    }

    public boolean getBuiltInZoomControls() {
        return mBuiltInZoomControls;
    }

    public void setDisplayZoomControls(boolean displayZoomControls) {
        mDisplayZoomControls = displayZoomControls;
    } /* see setBuiltInZoomControls */

    public boolean getDisplayZoomControls() {
        return mDisplayZoomControls;
    }

    public void setLoadsImagesAutomatically(boolean loadsImagesAutomatically) {
        mLoadsImagesAutomatically = loadsImagesAutomatically;
        native_set_auto_load_images(webview, loadsImagesAutomatically);
    }

    public boolean getLoadsImagesAutomatically() {
        return mLoadsImagesAutomatically;
    }

    /* WebKitGTK 6.0 exposes only set_zoom_level/get_zoom_level -- no
     * allow-zooming gate (pinch zoom is the GtkScrollable's), so
     * AOSP's toggle has no backend here; recorded, not faked. */
    @Deprecated
    public void setSupportZoom(boolean supportZoom) {
        mSupportZoom = supportZoom;
    } /* no user-zoom policy toggle in WebKit2; see setBuiltInZoomControls */

    @Deprecated
    public boolean supportZoom() {
        return mSupportZoom;
    }

    /* No wide-viewport toggle; the meta viewport tag in the page
     * decides (WebKit2 default). */
    /* WebKit2 obeys <meta viewport> per spec; no wide-viewport
     * override property. */
    public void setUseWideViewPort(boolean useWideViewPort) {
        mUseWideViewPort = useWideViewPort;
    }

    public boolean getUseWideViewPort() {
        return mUseWideViewPort;
    }

    /* AOSP textZoom scales only text; WebKit's zoom level scales the
     * whole page -- close enough to wire (100 = 1.0). The cache
     * backs the getter. */
    public void setTextZoom(int textZoom) {
        mTextZoom = textZoom;
        native_set_zoom_level(webview, textZoom / 100.0f);
    }

    /* WebView.zoomBy/setInitialScale keep the Java-side scale and
     * drive the engine through this (WebKit2 has no get_zoom_level
     * binding the view could read back). */
    void applyZoomLevel(float scale) {
        mTextZoom = (int) (scale * 100);
        native_set_zoom_level(webview, scale);
    }

    public int getTextZoom() {
        return mTextZoom;
    }

    /* WebKit2's app cache (deprecated) is always on; no toggle. */
    /* WebKit2's offline application cache toggle (the fork dropped it). */
    public void setAppCacheEnabled(boolean enabled) {
        mAppCacheEnabled = enabled;
        native_set_app_cache_enabled(webview, enabled);
    }

    public boolean getAppCacheEnabled() {
        return mAppCacheEnabled;
    }

    /* No app-cache size/path API in WebKit2 (managed by the network
     * process); cached for the getter. */
    public void setAppCachePath(String path) {
        mAppCachePath = path;
    }

    public String getAppCachePath() {
        return mAppCachePath;
    }

    /* Deprecated app cache: always on in WebKit2, no size cap. */
    public void setAppCacheMaxSize(long size) {
        mAppCacheMaxSize = size;
    }

    public long getAppCacheMaxSize() {
        return mAppCacheMaxSize;
    }

    /* WebKit2's overview/fit mode follows the page's viewport meta
     * (same as setUseWideViewPort). */
    public void setLoadWithOverviewMode(boolean overview) {
        mLoadWithOverviewMode = overview;
    } /* no overview/fit-width toggle in WebKit2 */

    public boolean getLoadWithOverviewMode() {
        return mLoadWithOverviewMode;
    }

    /* WebKit2's network process manages priority. */
    @Deprecated
    public void setRenderPriority(RenderPriority priority) {
    } /* no render-priority property in WebKit2 */

    /* Network blocking follows the sandbox's INTERNET permission
     * policy, not a view setting. */
    /* Network access is the sandbox policy (docs/sandbox.md), not a
     * per-view setting; cached for the getter. */
    public void setBlockNetworkLoads(boolean block) {
        mBlockNetworkLoads = block;
    }

    public boolean getBlockNetworkLoads() {
        return mBlockNetworkLoads;
    }

    /* webkit_web_context_set_mixed_content_policy is absent in this
     * WebKitGTK 6.0 build (see 2b374175); documented no-op on the
     * engine, cached for the getter. */
    public void setMixedContentMode(int mode) {
        mMixedContentMode = mode;
    }

    public int getMixedContentMode() {
        return mMixedContentMode;
    }

    /* No per-view image-block toggle beyond auto-load (see
     * setLoadsImagesAutomatically); cached for the getter. */
    public void setBlockNetworkImage(boolean block) {
        mBlockNetworkImage = block;
    } /* no image-block toggle; auto_load_images gates all images */

    public boolean getBlockNetworkImage() {
        return mBlockNetworkImage;
    }

    /* WebKit2 always provides DOM storage (localStorage); no
     * enable flag. Recording the constant-on subsystem (D26): the
     * cache holds the app's value, the engine ignores it. */
    public void setDomStorageEnabled(boolean flag) {
        mDomStorageEnabled = flag;
    }

    public boolean getDomStorageEnabled() {
        return mDomStorageEnabled;
    }

    public void setMediaPlaybackRequiresUserGesture(boolean require) {
        mMediaPlaybackRequiresUserGesture = require;
        native_set_media_playback_requires_user_gesture(webview, require);
    }

    public boolean getMediaPlaybackRequiresUserGesture() {
        return mMediaPlaybackRequiresUserGesture;
    }

    /* webkit_settings_set_javascript_can_open_windows_automatically
     * exists (line 111 of WebKitSettings.h). */
    public void setJavaScriptCanOpenWindowsAutomatically(boolean flag) {
        mJavaScriptCanOpenWindowsAutomatically = flag;
        native_set_javascript_can_open_windows_automatically(webview, flag);
    }

    public boolean getJavaScriptCanOpenWindowsAutomatically() {
        return mJavaScriptCanOpenWindowsAutomatically;
    }

    /* WebKit2 dropped the WebSQL database subsystem; no toggle. */
    public void setDatabaseEnabled(boolean enabled) {
        mDatabaseEnabled = enabled;
    }

    public boolean getDatabaseEnabled() {
        return mDatabaseEnabled;
    }

    @Deprecated
    public void setDatabasePath(String path) {
        mDatabasePath = path;
    } /* see setDatabaseEnabled */

    @Deprecated
    public String getDatabasePath() {
        return mDatabasePath;
    }

    /* webkit_settings_set_allow_universal_access_from_file_urls
     * (WebKitSettings.h:410); cached for the getter. */
    @Deprecated
    public void setAllowUniversalAccessFromFileURLs(boolean allow) {
        mAllowUniversalAccessFromFileURLs = allow;
        native_set_allow_universal_access_from_file_urls(webview, allow);
    }

    @Deprecated
    public boolean getAllowUniversalAccessFromFileURLs() {
        return mAllowUniversalAccessFromFileURLs;
    }

    /* See setGeolocationEnabled. */
    @Deprecated
    public void setGeolocationDatabasePath(String path) {
        mGeolocationDatabasePath = path;
    } /* geolocation is the ATL_UGLY_ENABLE_LOCATION opt-in */

    @Deprecated
    public String getGeolocationDatabasePath() {
        return mGeolocationDatabasePath;
    }

    /* No form-data store in WebKit2 (autofill is the web process's);
     * cached for the deprecated getter. */
    @Deprecated
    public void setSaveFormData(boolean save) {
        mSaveFormData = save;
    }

    @Deprecated
    public boolean getSaveFormData() {
        return mSaveFormData;
    }

    /* content:// scheme handling is ATL's own URL mapping; no
     * WebKit2 toggle; cached for the getter. */
    public void setAllowContentAccess(boolean allow) {
        mAllowContentAccess = allow;
    }

    public boolean getAllowContentAccess() {
        return mAllowContentAccess;
    }

    /* AOSP's file-URL cross-access toggle; WebKit2 has the 1:1
     * allow-file-access-from-file-urls setting (the fork dropped it);
     * cached for the getter. */
    @Deprecated
    public void setAllowFileAccessFromFileURLs(boolean allow) {
        mAllowFileAccessFromFileURLs = allow;
        native_set_allow_file_access_from_file_urls(webview, allow);
    }

    @Deprecated
    public boolean getAllowFileAccessFromFileURLs() {
        return mAllowFileAccessFromFileURLs;
    }

    /* AOSP's focus policy hook; no WebKit2 property; cached. */
    public void setNeedInitialFocus(boolean flag) {
        mNeedInitialFocus = flag;
    }

    /* Font families: WebKitSettings exposes default-font-family and
     * friends, but the fork's JNI has no bindings for them yet; the
     * cache answers like Android's WebView (the value the app set,
     * or Android's default). */
    public void setStandardFontFamily(String font) {
        mStandardFontFamily = font;
    }

    public String getStandardFontFamily() {
        return mStandardFontFamily;
    }

    public void setSansSerifFontFamily(String font) {
        mSansSerifFontFamily = font;
    }

    public String getSansSerifFontFamily() {
        return mSansSerifFontFamily;
    }

    public void setSerifFontFamily(String font) {
        mSerifFontFamily = font;
    }

    public String getSerifFontFamily() {
        return mSerifFontFamily;
    }

    public void setCursiveFontFamily(String font) {
        mCursiveFontFamily = font;
    }

    public String getCursiveFontFamily() {
        return mCursiveFontFamily;
    }

    public void setFantasyFontFamily(String font) {
        mFantasyFontFamily = font;
    }

    public String getFantasyFontFamily() {
        return mFantasyFontFamily;
    }

    public void setFixedFontFamily(String font) {
        mFixedFontFamily = font;
    }

    public String getFixedFontFamily() {
        return mFixedFontFamily;
    }

    public void setDefaultTextEncodingName(String encoding) {
        mDefaultTextEncodingName = encoding;
    }

    public String getDefaultTextEncodingName() {
        return mDefaultTextEncodingName;
    }

    public void setDefaultFontSize(int fontSize) {
        mDefaultFontSize = fontSize;
    }

    public int getDefaultFontSize() {
        return mDefaultFontSize;
    }

    public void setDefaultFixedFontSize(int fontSize) {
        mDefaultFixedFontSize = fontSize;
    }

    public int getDefaultFixedFontSize() {
        return mDefaultFixedFontSize;
    }

    public void setMinimumFontSize(int fontSize) {
        mMinimumFontSize = fontSize;
    }

    public int getMinimumFontSize() {
        return mMinimumFontSize;
    }

    public void setMinimumLogicalFontSize(int fontSize) {
        mMinimumLogicalFontSize = fontSize;
    }

    public int getMinimumLogicalFontSize() {
        return mMinimumLogicalFontSize;
    }

    /* API 29 darkening opt-in: WebKitGTK has no algorithmic-darkening
     * property; cached for the getter. */
    public void setAlgorithmicDarkeningAllowed(boolean allow) {
        mAlgorithmicDarkeningAllowed = allow;
    }

    public boolean isAlgorithmicDarkeningAllowed() {
        return mAlgorithmicDarkeningAllowed;
    }

    /* API 21 offscreen rasterization: no WebKit2 toggle; cached. */
    public void setOffscreenPreRaster(boolean enabled) {
        mOffscreenPreRaster = enabled;
    }

    public boolean getOffscreenPreRaster() {
        return mOffscreenPreRaster;
    }

    /* API 27 SafeBrowsing: the fork has no SafeBrowsing service;
     * cached for the getter. */
    public void setSafeBrowsingEnabled(boolean flag) {
        mSafeBrowsingEnabled = flag;
    }

    public boolean getSafeBrowsingEnabled() {
        return mSafeBrowsingEnabled;
    }

    /* API 23 text-selection menu item mask; no WebKit2 property. */
    public void setDisabledActionModeMenuItems(int menuItems) {
        mDisabledActionModeMenuItems = menuItems;
    }

    public int getDisabledActionModeMenuItems() {
        return mDisabledActionModeMenuItems;
    }

    /* Deprecated WebKit1-era hooks (no engine backend; cached so
     * apps that read them back get their own value). */
    @Deprecated
    public void setLightTouchEnabled(boolean enabled) {
        mLightTouchEnabled = enabled;
    }

    @Deprecated
    public boolean getLightTouchEnabled() {
        return mLightTouchEnabled;
    }

    @Deprecated
    public void setEnableSmoothTransition(boolean enable) {
        mEnableSmoothTransition = enable;
    }

    @Deprecated
    public boolean enableSmoothTransition() {
        return mEnableSmoothTransition;
    }

    @Deprecated
    public void setPluginState(PluginState state) {
        mPluginState = state;
    } /* WebKit2 has no NPAPI plugins */

    @Deprecated
    public PluginState getPluginState() {
        return mPluginState;
    }

    @Deprecated
    public void setDefaultZoom(ZoomDensity zoom) {
        mDefaultZoom = zoom;
    }

    @Deprecated
    public ZoomDensity getDefaultZoom() {
        return mDefaultZoom;
    }

    @Deprecated
    public void setTextSize(TextSize size) {
        /* AOSP maps the enum to a text-zoom percentage; the fork's
         * setTextZoom drives the whole-page zoom instead. */
        setTextZoom(size == TextSize.SMALLER ? 80
                : size == TextSize.LARGER ? 125
                : size == TextSize.LARGEST ? 150 : 100);
    }

    @Deprecated
    public TextSize getTextSize() {
        if (mTextZoom <= 80) {
            return TextSize.SMALLER;
        }
        if (mTextZoom >= 150) {
            return TextSize.LARGEST;
        }
        if (mTextZoom >= 125) {
            return TextSize.LARGER;
        }
        return TextSize.NORMAL;
    }

    /* API 29 force-dark (deprecated in 33): the fork has no
     * WebView.setForceDark native; cached for the getter. */
    @Deprecated
    public void setForceDark(int forceDarkMode) {
        mForceDark = forceDarkMode;
    }

    @Deprecated
    public int getForceDark() {
        return mForceDark;
    }

    private native String native_get_user_agent_string(long webview);
    private native void native_set_user_agent_string(long webview, String ua);
    private native void native_set_enable_javascript(long webview, boolean enabled);
    private native void native_set_auto_load_images(long webview, boolean enabled);
    private native void native_set_zoom_level(long webview, float level);
    private native void native_set_media_playback_requires_user_gesture(long webview, boolean require);
    private native void native_set_javascript_can_open_windows_automatically(long webview, boolean flag);
    private native void native_set_allow_universal_access_from_file_urls(long webview, boolean allow);
    private native void native_set_allow_file_access_from_file_urls(long webview, boolean allow);
    private native void native_set_app_cache_enabled(long webview, boolean enabled);
}
