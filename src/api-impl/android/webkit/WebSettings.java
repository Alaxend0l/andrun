package android.webkit;

/* WebSettings lives on the WebView's WebKitSettings object:
 * native_webview_get_settings returns the pointer (0 when the
 * WebView ran without the ATL_UGLY_ENABLE_WEBVIEW opt-in, in which
 * case every setter no-ops -- the View fallback has no settings).
 * AOSP setters that map 1:1 to a WebKitSettings property are wired
 * (found hunting silent stubs for AnkiDroid's HTML pages,
 * 2026-12-03: setJavaScriptEnabled/setLoadsImagesAutomatically etc.
 * were empty bodies). Setters with no WebKit2 toggle are kept as
 * documented no-ops: WebKit2's multiprocess model always enables
 * DOM storage, databases and the app cache, and has no password or
 * form-data stores to toggle -- recording the gap, not faking it
 * (D26). */
public class WebSettings {

	public static enum LayoutAlgorithm {
		NORMAL,
		NARROW_COLUMNS,
	}

	public static enum RenderPriority {
		HIGH,
	}

	private final long webview;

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

	public String getUserAgentString() {
		return native_get_user_agent_string(webview);
	}

	public void setUserAgentString(String userAgentString) {
		native_set_user_agent_string(webview, userAgentString);
	}

	/* No WebKit2 toggle for window.open policy (navigation policy
	 * decisions handle it); kept as a no-op. */
	public void setSupportMultipleWindows(boolean supportMultipleWindows) {}

	public void setJavaScriptEnabled(boolean javaScriptEnabled) {
		native_set_enable_javascript(webview, javaScriptEnabled);
	}

	/* WebKit2 keeps no password store the app can toggle. */
	public void setSavePassword(boolean savePassword) {}

	/* Geolocation is the ATL_UGLY_ENABLE_LOCATION opt-in
	 * (Context.getSystemService), not a per-view setting. */
	public void setGeolocationEnabled(boolean enabled) {}

	/* WebKit2's cache is managed by the network process; AOSP's
	 * MODE_* constants have no per-view equivalent (clearCache()
	 * clears it). Documented no-op. */
	public void setCacheMode(int dummy) {}

	/* WebKit2 always uses its own layout algorithm. */
	public void setLayoutAlgorithm(LayoutAlgorithm layoutAlgorithm) {}

	/* file:// access policy is enforced by the android-asset scheme
	 * registration and the sandbox, not a WebKitSettings flag. */
	public void setAllowFileAccess(boolean allowFileAccess) {}

	/* WebKitGTK has no built-in zoom-control UI; pinch zoom is
	 * always available (setInitialScale/setZoomLevel drive it). */
	public void setBuiltInZoomControls(boolean builtInZoomControls) {}

	public void setDisplayZoomControls(boolean displayZoomControls) {}

	public void setLoadsImagesAutomatically(boolean loadsImagesAutomatically) {
		native_set_auto_load_images(webview, loadsImagesAutomatically);
	}

	/* WebKitGTK 6.0 exposes only set_zoom_level/get_zoom_level -- no
	 * allow-zooming gate (pinch zoom is the GtkScrollable's), so
	 * AOSP's toggle has no backend here; recorded, not faked. */
	public void setSupportZoom(boolean supportZoom) {}

	/* No wide-viewport toggle; the meta viewport tag in the page
	 * decides (WebKit2 default). */
	public void setUseWideViewPort(boolean useWideViewPort) {}

	/* AOSP textZoom scales only text; WebKit's zoom level scales the
	 * whole page -- close enough to wire (100 = 1.0). */
	public void setTextZoom(int textZoom) {
		native_set_zoom_level(webview, textZoom / 100.0f);
	}

	/* WebKit2's app cache (deprecated) is always on; no toggle. */
	public void setAppCacheEnabled(boolean enabled) {}

	public void setAppCachePath(String path) {}

	/* WebKit2's overview/fit mode follows the page's viewport meta
	 * (same as setUseWideViewPort). */
	public void setLoadWithOverviewMode(boolean overview) {}

	public void setRenderPriority(RenderPriority priority) {}

	/* Network blocking follows the sandbox's INTERNET permission
	 * policy, not a view setting. */
	public void setBlockNetworkLoads(boolean block) {}

	/* WebKitSettings in this WebKitGTK build has no mixed-content
	 * policy property (grep of WebKitSettings.h finds none) --
	 * AOSP's MODE_* constants have no backend here; recorded as a
	 * documented no-op rather than faked. */
	public void setMixedContentMode(int mode) {}

	/* No per-view image-block toggle beyond auto-load (see
	 * setLoadsImagesAutomatically). */
	public void setBlockNetworkImage(boolean block) {}

	/* WebKit2 always provides DOM storage (localStorage); no
	 * enable flag. Recording the constant-on subsystem (D26). */
	public void setDomStorageEnabled(boolean flag) {}

	public void setMediaPlaybackRequiresUserGesture(boolean require) {
		native_set_media_playback_requires_user_gesture(webview, require);
	}

	/* webkit_settings_set_javascript_can_open_windows_automatically
	 * exists (line 111 of WebKitSettings.h). */
	public void setJavaScriptCanOpenWindowsAutomatically(boolean flag) {
		native_set_javascript_can_open_windows_automatically(webview, flag);
	}

	/* Deprecated app cache: always on in WebKit2, no size cap. */
	public void setAppCacheMaxSize(long size) {}

	/* WebSQL databases are always available in WebKit2. */
	public void setDatabaseEnabled(boolean enabled) {}

	public void setDatabasePath(String path) {}

	/* webkit_settings_set_allow_universal_access_from_file_urls
	 * (WebKitSettings.h:410). */
	public void setAllowUniversalAccessFromFileURLs(boolean allow) {
		native_set_allow_universal_access_from_file_urls(webview, allow);
	}

	/* See setGeolocationEnabled. */
	public void setGeolocationDatabasePath(String path) {}

	/* No form-data store in WebKit2 (autofill is the web process's). */
	public void setSaveFormData(boolean save) {}

	/* content:// access is resolved by the asset scheme + ContentResolver,
	 * not a WebKitSettings flag. */
	public void setAllowContentAccess(boolean allow) {}

	public void setAllowFileAccessFromFileURLs(boolean allow) {}

	private native long native_webview_get_settings(long webview);
	private native String native_get_user_agent_string(long webview);
	private native void native_set_user_agent_string(long webview, String ua);
	private native void native_set_enable_javascript(long webview, boolean enabled);
	private native void native_set_auto_load_images(long webview, boolean enabled);
	private native void native_set_allow_zooming(long webview, boolean allowed);
	private native void native_set_zoom_level(long webview, float level);
	private native void native_set_mixed_content_policy(long webview, int policy);
	private native void native_set_media_playback_requires_user_gesture(long webview, boolean require);
	private native void native_set_javascript_can_open_windows_automatically(long webview, boolean flag);
	private native void native_set_allow_universal_access_from_file_urls(long webview, boolean allow);
}
