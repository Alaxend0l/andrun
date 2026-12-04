/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * ConsoleMessage: the JS console log record passed to
 * WebChromeClient.onConsoleMessage. Same surface as Android's
 * android.webkit.ConsoleMessage (accessor-style names without get
 * prefixes, as AOSP declares them) plus the MessageLevel enum.
 * Plain data holder - AOSP's object is also built Java-side by the
 * WebView glue, so there is no fork deviation.
 */
package android.webkit;

public class ConsoleMessage {

    public enum MessageLevel {
        DEBUG,
        ERROR,
        LOG,
        TIP,
        WARNING,
    }

    private final String mSourceId;
    private final String mMessage;
    private final int mLineNumber;
    private final MessageLevel mLevel;

    public ConsoleMessage(String sourceId, String message, int lineNumber,
            MessageLevel level) {
        mSourceId = sourceId;
        mMessage = message;
        mLineNumber = lineNumber;
        mLevel = level;
    }

    public String sourceId() {
        return mSourceId;
    }

    public String message() {
        return mMessage;
    }

    public int lineNumber() {
        return mLineNumber;
    }

    public MessageLevel messageLevel() {
        return mLevel;
    }
}
