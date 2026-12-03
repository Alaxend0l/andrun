package android.webkit;

/* AOSP declares ValueCallback<T> with onReceiveValue(T); the bare
 * interface made every caller a raw type (WebView.evaluateJavascript
 * could not call onReceiveValue -- "type ValueCallback does not take
 * parameters"). Apps pass ValueCallback<String> for
 * evaluateJavascript and ValueCallback<Uri[]> for file pickers. */
public interface ValueCallback<T> {
	void onReceiveValue(T value);
}
