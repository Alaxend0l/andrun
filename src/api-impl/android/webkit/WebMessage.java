/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebMessage: a string payload plus optional message ports, used
 * by WebView.postWebMessage and WebMessagePort.postMessage. Plain
 * value holder, exactly as AOSP declares it (no fork deviation).
 */
package android.webkit;

public class WebMessage {

    private final String mData;
    private final WebMessagePort[] mPorts;

    public WebMessage(String data) {
        mData = data;
        mPorts = null;
    }

    public WebMessage(String data, WebMessagePort[] ports) {
        mData = data;
        mPorts = ports;
    }

    public String getData() {
        return mData;
    }

    @android.annotation.Nullable
    public WebMessagePort[] getPorts() {
        return mPorts;
    }
}
