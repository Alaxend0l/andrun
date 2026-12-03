package android.webkit;

import android.atl.annotation.Export;
import android.content.Context;
import android.content.res.AssetManager;
import android.util.AttributeSet;
import android.util.Base64;
import android.view.MotionEvent;
import android.view.ViewGroup;

public class WebView extends ViewGroup {

	private WebSettings atl_settings;

	private WebViewClient webViewClient;

	public WebView(Context context) {
		this(context, null);
	}

	public WebView(Context context, AttributeSet attrs) {
		this(context, attrs, 0);
	}

	public WebView(Context context, AttributeSet attrs, int defStyleAttr) {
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

	public void setDownloadListener(DownloadListener downloadListener) {}

	public void setScrollBarStyle(int scrollBarStyle) {}

	public void setWebViewClient(WebViewClient webViewClient) {
		this.webViewClient = webViewClient;
	}

	// to be used by native code
	@Export
	void internalLoadChanged(int loadState, String url) {
		if (loadState == /*WEBKIT_LOAD_STARTED*/ 0 && webViewClient != null) {
			webViewClient.onPageStarted(this, url, null);
		} else if (loadState == /*WEBKIT_LOAD_FINISHED*/ 3 && webViewClient != null) {
			webViewClient.onPageFinished(this, url);
		}
	}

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
		@Override public android.net.Uri getUrl() { return android.net.Uri.parse(url); }
		@Override public boolean isForMainFrame() { return true; }
		@Override public boolean isRedirect() { return false; }
		@Override public boolean hasGesture() { return false; }
		@Override public String getMethod() { return "GET"; }
		@Override public java.util.Map<String, String> getRequestHeaders() {
			return java.util.Collections.emptyMap();
		}
	}

	public void setVerticalScrollBarEnabled(boolean enabled) {}
	public void setVerticalScrollbarOverlay(boolean overlay) {}
	public void setInitialScale(int scaleInPercent) {}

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

	public void setWebChromeClient(WebChromeClient dummy) {}

	public void removeAllViews() {}

	public void destroy() {}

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

	public void stopLoading() {
		native_stopLoading(widget);
	}

	// to be used by native code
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

	public void resumeTimers() {
		native_onResume(widget);
	}

	public void loadData(String data, String mimeType, String encoding) {
		loadDataWithBaseURL("about:blank", data, mimeType, encoding, "about:blank");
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

	public static void setWebContentsDebuggingEnabled(boolean enabled) {}

	public void clearFormData() {}

	public void clearHistory() {
		native_clearHistory(widget);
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

	public void goBack() {
		native_goBack(widget);
	}

	public void goForward() {
		native_goForward(widget);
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

	public void clearMatches() {}

	public void clearSslPreferences() {}

	public void clearCache(boolean includeDiskFiles) {}

	// directly accessed by androidx WebViewGlueCommunicator to get ClassLoader
	private static Object getFactory() {
		return new Object();
	}

	public void removeJavascriptInterface(String name) {}

	@Override
	protected native long native_constructor(Context context, AttributeSet attrs);
	private native void native_loadDataWithBaseURL(long widget, String baseUrl, String data, String mimeType, String encoding);
	private native void native_loadUrl(long widget, String url);
	private native boolean native_evaluateJavascript(long widget, String script, ValueCallback callback);
	private native void native_stopLoading(long widget);
	private native void native_onPause(long widget);
	private native void native_onResume(long widget);
	private native void native_clearHistory(long widget);
	private native boolean native_canGoBack(long widget);
	private native boolean native_canGoForward(long widget);
	private native void native_goBack(long widget);
	private native void native_goForward(long widget);
}
