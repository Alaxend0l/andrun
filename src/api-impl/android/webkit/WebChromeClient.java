/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebChromeClient: the UI/dialog callback surface apps implement.
 * The fork's earlier version was an empty class - every override
 * (onJsAlert, onProgressChanged, onReceivedTitle, ...) was a missing
 * declaration. This is the full AOSP API 33 member list with AOSP
 * default returns: the onJs* hooks return false (the WebView shows
 * its own dialog), onConsoleMessage/onCreateWindow/onShowFileChooser
 * return false, the deprecated onJsTimeout returns true, the
 * deprecated 3-arg onShowCustomView delegates to the 2-arg form,
 * and the video-poster getters return null (Android's answers when
 * no poster is set). Which callbacks the WebKitGTK 6.0 glue can
 * actually fire (title/progress/console: yes via
 * src/api-impl-jni/widgets/android_webkit_WebView.c; custom views,
 * file choosers, windows: no WebKit2 hook yet) follows the engine's
 * events - the declarations exist so app code links and overrides
 * are kept (D27).
 */
package android.webkit;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Message;
import android.view.View;

public class WebChromeClient {

    /* Fullscreen-mode exit handle passed to onShowCustomView. */
    public static interface CustomViewCallback {
        void onCustomViewHidden();
    }

    /* Abstract description of the file<input> prompt (API 21); the
     * WebView implementation supplies the concrete object. All
     * AOSP constants and abstract accessors, plus the static
     * parseResult() over a file-chooser Activity result (AOSP's
     * documented behaviour: null unless RESULT_OK, then data or
     * clipData URIs). */
    public abstract static class FileChooserParams {

        public static final int MODE_OPEN = 0;
        public static final int MODE_OPEN_MULTIPLE = 1;
        public static final int MODE_SAVE = 3;

        public FileChooserParams() {
        }

        public abstract Intent createIntent();

        public abstract String[] getAcceptTypes();

        public abstract int getMode();

        public abstract boolean isCaptureEnabled();

        @android.annotation.Nullable
        public abstract CharSequence getTitle();

        @android.annotation.Nullable
        public abstract String getFilenameHint();

        @android.annotation.Nullable
        public static Uri[] parseResult(int resultCode, Intent intent) {
            if (intent == null || resultCode != android.app.Activity.RESULT_OK) {
                return null;
            }
            android.content.ClipData clip = intent.getClipData();
            if (clip != null) {
                Uri[] result = new Uri[clip.getItemCount()];
                for (int i = 0; i < clip.getItemCount(); i++) {
                    result[i] = clip.getItemAt(i).getUri();
                }
                return result;
            }
            Uri data = intent.getData();
            return data != null ? new Uri[] { data } : null;
        }
    }

    /* AOSP's default: null poster (the WebView paints its own
     * loading placeholder). */
    @android.annotation.Nullable
    public Bitmap getDefaultVideoPoster() {
        return null;
    }

    @android.annotation.Nullable
    public View getVideoLoadingProgressView() {
        return null;
    }

    public void getVisitedHistory(ValueCallback<String[]> callback) {
    }

    public void onCloseWindow(WebView window) {
    }

    /* AOSP's deprecated flat form; the default does nothing (the
     * native engine logs the message). */
    @Deprecated
    public void onConsoleMessage(String message, int lineNumber, String sourceID) {
    }

    /* AOSP's default: false, the WebView logs it natively. */
    public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
        return false;
    }

    /* AOSP's default: false, the WebView handles window.open. */
    public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture,
            Message resultMsg) {
        return false;
    }

    /* Deprecated WebSQL quota prompt (the QuotaUpdater type is
     * WebStorage.QuotaUpdater); default no-op. */
    @Deprecated
    public void onExceededDatabaseQuota(String url, String databaseIdentifier,
            long quota, long estimatedDatabaseSize, long totalQuota,
            WebStorage.QuotaUpdater quotaUpdater) {
    }

    public void onGeolocationPermissionsHidePrompt() {
    }

    public void onGeolocationPermissionsShowPrompt(String origin,
            GeolocationPermissions.Callback callback) {
    }

    public void onHideCustomView() {
    }

    /* AOSP defaults for the JS dialog hooks: false, the WebView
     * shows its own dialog. */
    public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
        return false;
    }

    public boolean onJsBeforeUnload(WebView view, String url, String message,
            JsResult result) {
        return false;
    }

    public boolean onJsConfirm(WebView view, String url, String message,
            JsResult result) {
        return false;
    }

    public boolean onJsPrompt(WebView view, String url, String message,
            String defaultValue, JsPromptResult result) {
        return false;
    }

    /* AOSP's deprecated timeout hook: true by default. */
    @Deprecated
    public boolean onJsTimeout() {
        return true;
    }

    /* AOSP's default denies nothing yet: the WebView cancels the
     * request if the app never grants. */
    public void onPermissionRequest(PermissionRequest request) {
    }

    public void onPermissionRequestCanceled(PermissionRequest request) {
    }

    public void onProgressChanged(WebView view, int newProgress) {
    }

    public void onReceivedIcon(WebView view, Bitmap icon) {
    }

    public void onReceivedTitle(WebView view, String title) {
    }

    public void onReceivedTouchIconUrl(WebView view, String url,
            boolean precomposed) {
    }

    public void onRequestFocus(WebView view) {
    }

    /* AOSP default: the deprecated 3-arg form delegates to the
     * 2-arg one (the extra int was the old visibility snapshot). */
    @Deprecated
    public void onShowCustomView(View view, int requestedOrientation,
            CustomViewCallback callback) {
        onShowCustomView(view, callback);
    }

    public void onShowCustomView(View view, CustomViewCallback callback) {
    }

    /* AOSP's default: false, the WebView shows its own picker. */
    public boolean onShowFileChooser(WebView view,
            ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
        return false;
    }
}
