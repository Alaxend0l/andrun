/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebMessagePort (+ nested WebMessageCallback): the channel end
 * returned by WebView.createWebMessageChannel for
 * window.postMessage bridging. AOSP declares the port abstract
 * (the native WebView supplies the concrete object); the fork
 * mirrors the abstract public surface with an internal Adapter.
 * WebKitGTK's user-message handler has no JNI binding in the fork
 * yet, so postMessage/setWebMessageCallback record the state with
 * no delivery and close marks the port closed - the missing
 * bridge is recorded (D26), not faked with a local echo.
 */
package android.webkit;

import android.os.Handler;

public abstract class WebMessagePort {

    /* The callback a port answers incoming messages with. AOSP
     * declares it abstract static with a public constructor. */
    public abstract static class WebMessageCallback {
        public WebMessageCallback() {
        }

        public abstract void onMessage(WebMessage message);
    }

    /* Concrete adapter AOSP keeps inside the WebView implementation. */
    static class Adapter extends WebMessagePort {
        private WebMessageCallback mCallback;
        private Handler mHandler;
        private boolean mClosed;

        @Override
        public void postMessage(WebMessage message) {
            /* No webkit_web_view_post_message binding yet (D26). */
        }

        @Override
        public void setWebMessageCallback(WebMessageCallback callback) {
            setWebMessageCallback(callback, null);
        }

        @Override
        public void setWebMessageCallback(WebMessageCallback callback, Handler handler) {
            mCallback = callback;
            mHandler = handler;
        }

        @Override
        public void close() {
            mClosed = true;
        }
    }

    /* AOSP's constructor is package-private on the abstract base. */
    WebMessagePort() {
    }

    public abstract void postMessage(WebMessage message);

    public abstract void setWebMessageCallback(WebMessageCallback callback);

    public abstract void setWebMessageCallback(WebMessageCallback callback, Handler handler);

    public abstract void close();
}
