/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * JsPromptResult: JsResult plus the entered value, passed to
 * WebChromeClient.onJsPrompt. AOSP keeps the constructor
 * package-private and adds confirm(String); the fork records the
 * value on package-private state for the WebView glue (AOSP keeps it
 * native-side).
 */
package android.webkit;

public class JsPromptResult extends JsResult {

    /* AOSP's constructor is package-private. */
    JsPromptResult() {
    }

    public final void confirm(String value) {
        mValue = value;
        confirm();
    }

    /* Package-private view for the WebView glue. */
    String getValue() {
        return mValue;
    }

    private String mValue;
}
