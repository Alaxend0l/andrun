#include <gio/gunixinputstream.h>
#include <gtk/gtk.h>
#include <webkit/webkit.h>

#include <androidfw/androidfw_c_api.h>

#include "../defines.h"
#include "../util.h"

#include "../AssetInputStream.h"
#include "WrapperWidget.h"

#include "../generated_headers/android_view_View.h"
#include "../generated_headers/android_webkit_WebView.h"

static void asset_uri_scheme_request_cb(WebKitURISchemeRequest *request, gpointer user_data)
{
	const gchar *path = webkit_uri_scheme_request_get_path(request);
	if (path == NULL)
		return;
	path += 1; // remove the leading '/'
	JNIEnv *env = get_jni_env();
	WrapperWidget *wrapper = WRAPPER_WIDGET(gtk_widget_get_parent(GTK_WIDGET(webkit_uri_scheme_request_get_web_view(request))));
	jobject asset_manager_obj = J__WebView__internalGetAssetManager(env, wrapper->jobj);
	struct AssetManager *asset_manager = _PTR(_GET_LONG_FIELD(asset_manager_obj, "mObject"));
	struct Asset *asset = AssetManager_openNonAsset(asset_manager, path, ACCESS_STREAMING);
	GInputStream *stream = asset_input_stream_new(asset);
	webkit_uri_scheme_request_finish(request, stream, Asset_getLength(asset), NULL);
	g_object_unref(stream);
}

static void web_view_load_changed(WebKitWebView *web_view, WebKitLoadEvent load_event, gpointer user_data)
{
	WrapperWidget *wrapper = WRAPPER_WIDGET(gtk_widget_get_parent(GTK_WIDGET(web_view)));
	JNIEnv *env = get_jni_env();
	J__WebView__internalLoadChanged(env, wrapper->jobj, load_event, _JSTRING(webkit_web_view_get_uri(web_view)));
}

static gboolean decide_policy(WebKitWebView *web_view, WebKitPolicyDecision *decision, WebKitPolicyDecisionType type, WrapperWidget *wrapper)
{
	if (type == WEBKIT_POLICY_DECISION_TYPE_NAVIGATION_ACTION) {
		WebKitNavigationPolicyDecision *nav = WEBKIT_NAVIGATION_POLICY_DECISION(decision);
		WebKitNavigationAction *action = webkit_navigation_policy_decision_get_navigation_action(nav);
		WebKitURIRequest *request = webkit_navigation_action_get_request(action);
		const gchar *uri = webkit_uri_request_get_uri(request);

		JNIEnv *env = get_jni_env();
		jboolean result = J__WebView__internalShouldOverrideUrlLoading(env, wrapper->jobj, _JSTRING(uri));
		if (result)
			webkit_policy_decision_ignore(decision);
		else
			webkit_policy_decision_use(decision);
		return result;
	}
	return FALSE;
}

JNIEXPORT jlong JNICALL Java_android_webkit_WebView_native_1constructor(JNIEnv *env, jobject this, jobject context, jobject attrs)
{
	/*
	 * many apps use webview just for fingerprinting or displaying ads, which seems like
	 * a waste of resources even if we deal with fingerprinting and ads in some other way
	 * in the future.
	 */
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return Java_android_view_View_native_1constructor(env, this, context, attrs);

	GtkWidget *wrapper = g_object_ref(wrapper_widget_new());
	GtkWidget *webview = webkit_web_view_new();
	wrapper_widget_set_child(WRAPPER_WIDGET(wrapper), webview);
	wrapper_widget_set_jobject(WRAPPER_WIDGET(wrapper), env, this);
	wrapper_widget_register_invalidation_listener(WRAPPER_WIDGET(wrapper));
	webkit_web_context_register_uri_scheme(webkit_web_view_get_context(WEBKIT_WEB_VIEW(webview)), "android-asset", asset_uri_scheme_request_cb, NULL, NULL);
	g_signal_connect(G_OBJECT(webview), "load-changed", G_CALLBACK(web_view_load_changed), NULL);
	g_signal_connect(webview, "decide-policy", G_CALLBACK(decide_policy), wrapper);
	return _INTPTR(webview);
}

/* WebSettings bridge: resolve the WebView's WebKitSettings (NULL
 * when the ATL_UGLY_ENABLE_WEBVIEW opt-in is off -- the View
 * fallback has no settings object -- so every setter NULL-checks).
 * getDefaultUserAgent/UA string round-trip webkit's own value
 * (the old constant "GDPR VIOLATION" made every page see a
 * placeholder UA). */
static WebKitSettings *webview_settings(jlong widget_ptr)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return NULL;
	return webkit_web_view_get_settings(_PTR(widget_ptr));
}

JNIEXPORT jstring JNICALL Java_android_webkit_WebSettings_default_1user_1agent(JNIEnv *env, jclass cls)
{
	/* AOSP derives the default UA from the WebKit version; this
	 * WebKitGTK build exposes no webkit_web_context_get_settings to
	 * read a shared default from (settings live per WebKitWebView),
	 * and with the opt-in off there is no view at all. Honest
	 * "unknown" rather than the fork's "GDPR VIOLATION" joke or a
	 * null that NPEs concatenating callers. Per-view UA round-trips
	 * exactly via getUserAgentString/setUserAgentString. */
	return _JSTRING("unknown");
}

JNIEXPORT jstring JNICALL Java_android_webkit_WebSettings_native_1get_1user_1agent_1string(JNIEnv *env, jobject this, jlong widget_ptr)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	return _JSTRING(settings ? webkit_settings_get_user_agent(settings) : "unknown");
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1user_1agent_1string(JNIEnv *env, jobject this, jlong widget_ptr, jstring ua)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	if (settings)
		webkit_settings_set_user_agent(settings, _CSTRING(ua));
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1enable_1javascript(JNIEnv *env, jobject this, jlong widget_ptr, jboolean enabled)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	if (settings)
		webkit_settings_set_enable_javascript(settings, enabled);
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1auto_1load_1images(JNIEnv *env, jobject this, jlong widget_ptr, jboolean enabled)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	if (settings)
		webkit_settings_set_auto_load_images(settings, enabled);
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1zoom_1level(JNIEnv *env, jobject this, jlong widget_ptr, jfloat level)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return;
	webkit_web_view_set_zoom_level(_PTR(widget_ptr), level);
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1media_1playback_1requires_1user_1gesture(JNIEnv *env, jobject this, jlong widget_ptr, jboolean require)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	if (settings)
		webkit_settings_set_media_playback_requires_user_gesture(settings, require);
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1javascript_1can_1open_1windows_1automatically(JNIEnv *env, jobject this, jlong widget_ptr, jboolean flag)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	if (settings)
		webkit_settings_set_javascript_can_open_windows_automatically(settings, flag);
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1allow_1universal_1access_1from_1file_1urls(JNIEnv *env, jobject this, jlong widget_ptr, jboolean allow)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	if (settings)
		webkit_settings_set_allow_universal_access_from_file_urls(settings, allow);
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1allow_1file_1access_1from_1file_1urls(JNIEnv *env, jobject this, jlong widget_ptr, jboolean allow)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	if (settings)
		webkit_settings_set_allow_file_access_from_file_urls(settings, allow);
}

JNIEXPORT void JNICALL Java_android_webkit_WebSettings_native_1set_1app_cache_enabled(JNIEnv *env, jobject this, jlong widget_ptr, jboolean enabled)
{
	WebKitSettings *settings = webview_settings(widget_ptr);
	if (settings)
		webkit_settings_set_enable_offline_web_application_cache(settings, enabled);
}

JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1loadUrl(JNIEnv *env, jobject this, jlong widget_ptr, jstring url)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return;

	WebKitWebView *webview = _PTR(widget_ptr);
	webkit_web_view_load_uri(webview, _CSTRING(url));
}

/* evaluateJavascript (found hunting silent stubs for the owner's
 * AnkiDroid session, 2026-12-03): AnkiDroid's HTML pages (tips,
 * deck descriptions, javascript: URLs) drive themselves through
 * evaluateJavascript; the fork's empty body meant JS never ran and
 * ValueCallback never fired. webkit_web_view_evaluate_javascript
 * (WebKitGTK >= 2.40) finishes on the JS thread; marshal JSCValue ->
 * Java String and call callback.onReceiveValue(Object) with a
 * global ref kept until the finish callback runs (AOSP: callback
 * may be null, result is the JSON-encoded value as a String). */
typedef struct {
	jobject callback;
} EvalJsData;

static void eval_js_cb(WebKitWebView *web_view, GAsyncResult *res, EvalJsData *data)
{
	GError *error = NULL;
	JSCValue *value = webkit_web_view_evaluate_javascript_finish(web_view, res, &error);
	if (error) {
		g_warning("evaluateJavascript: %s", error->message);
		g_error_free(error);
	}
	if (data->callback) {
		JNIEnv *env = get_jni_env();
		jstring result = value ? _JSTRING(jsc_value_to_string(value)) : NULL;
		jclass cls = _CLASS(data->callback);
		jmethodID m = _METHOD(cls, "onReceiveValue", "(Ljava/lang/Object;)V");
		(*env)->CallVoidMethod(env, data->callback, m, result);
		(*env)->DeleteLocalRef(env, cls);
		if (result)
			(*env)->DeleteLocalRef(env, result);
		(*env)->DeleteGlobalRef(env, data->callback);
	}
	if (value)
		g_object_unref(value);
	free(data);
}

JNIEXPORT jboolean JNICALL Java_android_webkit_WebView_native_1evaluateJavascript(JNIEnv *env, jobject this, jlong widget_ptr, jstring script, jobject callback)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return JNI_FALSE;

	WebKitWebView *webview = _PTR(widget_ptr);
	EvalJsData *data = malloc(sizeof *data);
	data->callback = callback ? (*env)->NewGlobalRef(env, callback) : NULL;
	webkit_web_view_evaluate_javascript(webview, _CSTRING(script), -1, NULL, NULL, NULL, (GAsyncReadyCallback)eval_js_cb, data);
	return JNI_TRUE;
}

JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1stopLoading(JNIEnv *env, jobject this, jlong widget_ptr)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return;
	webkit_web_view_stop_loading(_PTR(widget_ptr));
}

/* reload: webkit_web_view_reload re-requests the current URL
 * (AOSP reload() semantics; no override of the cache mode). */
JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1reload(JNIEnv *env, jobject this, jlong widget_ptr)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return;
	webkit_web_view_reload(_PTR(widget_ptr));
}

/* onPause/onResume: AOSP pauses drawing/timers. WebKitGTK 6.0 has
 * no freeze/thaw (that was WebKit1-era), so there is nothing to
 * pause at the web-process level; isPaused() reports false to match
 * (AOSP returns the real state, and the real state here is "never
 * pauses"). Recorded rather than faked. */
JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1onPause(JNIEnv *env, jobject this, jlong widget_ptr)
{
}

JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1onResume(JNIEnv *env, jobject this, jlong widget_ptr)
{
}

/* Navigation history (diary crashed with JNI-abort NoSuchMethodError
 * once WebView was enabled): direct webkit_web_view_can_go_back/
 * go_forward/go_back/go_forward calls. With the opt-in off the
 * widget is the plain View fallback, so answer false/no-op rather
 * than asserting on the wrong GObject type. clearHistory: WebKit2
 * keeps history in the network process; webkit_web_view_load_about_blank
 * has no history-clear API in this build, so the call is accepted
 * and the in-process list left as-is (recorded gap, not faked). */
JNIEXPORT jboolean JNICALL Java_android_webkit_WebView_native_1canGoBack(JNIEnv *env, jobject this, jlong widget_ptr)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return JNI_FALSE;
	return webkit_web_view_can_go_back(_PTR(widget_ptr)) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL Java_android_webkit_WebView_native_1canGoForward(JNIEnv *env, jobject this, jlong widget_ptr)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return JNI_FALSE;
	return webkit_web_view_can_go_forward(_PTR(widget_ptr)) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1goBack(JNIEnv *env, jobject this, jlong widget_ptr)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return;
	webkit_web_view_go_back(_PTR(widget_ptr));
}

JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1goForward(JNIEnv *env, jobject this, jlong widget_ptr)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return;
	webkit_web_view_go_forward(_PTR(widget_ptr));
}

JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1clearHistory(JNIEnv *env, jobject this, jlong widget_ptr)
{
	/* no history-clear entry point in WebKitGTK 6.0's public API;
	 * see comment above. */
}

JNIEXPORT void JNICALL Java_android_webkit_WebView_native_1loadDataWithBaseURL(JNIEnv *env, jobject this, jlong widget_ptr, jstring base_url, jstring data_jstr, jstring mime_type, jstring encoding)
{
	if (!getenv("ATL_UGLY_ENABLE_WEBVIEW"))
		return;

	WebKitWebView *webview = _PTR(widget_ptr);
	jsize data_len = (*env)->GetStringUTFLength(env, data_jstr);
	jsize data_jlen = (*env)->GetStringLength(env, data_jstr);
	char *data = malloc(data_len + 1); // + 1 for NUL
	(*env)->GetStringUTFRegion(env, data_jstr, 0, data_jlen, data);
	webkit_web_view_load_bytes(webview, g_bytes_new(data, data_len), mime_type ? _CSTRING(mime_type) : "text/html", encoding ? _CSTRING(encoding) : NULL, base_url ? _CSTRING(base_url) : NULL);
}
