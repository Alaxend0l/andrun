/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebResourceResponse: the substitution object returned from
 * WebViewClient.shouldInterceptRequest and the error object of
 * onReceivedHttpError. AOSP API 33 surface: both constructors (the
 * 3-arg form keeps mimeType/encoding/data; the API 21 6-arg form
 * adds statusCode + reasonPhrase + responseHeaders) and the
 * get/set helpers. The fork's earlier 8-line class dropped its
 * constructor arguments, so an intercepted response carried no
 * body, type or headers. Plain value holder, no fork deviation.
 */
package android.webkit;

import java.io.InputStream;
import java.util.Map;

public class WebResourceResponse {

    private String mMimeType;
    private String mEncoding;
    private int mStatusCode;
    private String mReasonPhrase;
    private Map<String, String> mResponseHeaders;
    private InputStream mData;

    public WebResourceResponse(String mimeType, String encoding, InputStream data) {
        mMimeType = mimeType;
        mEncoding = encoding;
        mData = data;
    }

    public WebResourceResponse(String mimeType, String encoding, int statusCode,
            String reasonPhrase, Map<String, String> responseHeaders, InputStream data) {
        mMimeType = mimeType;
        mEncoding = encoding;
        setStatusCodeAndReasonPhrase(statusCode, reasonPhrase);
        mResponseHeaders = responseHeaders;
        mData = data;
    }

    public String getMimeType() {
        return mMimeType;
    }

    public void setMimeType(String mimeType) {
        mMimeType = mimeType;
    }

    public String getEncoding() {
        return mEncoding;
    }

    public void setEncoding(String encoding) {
        mEncoding = encoding;
    }

    public int getStatusCode() {
        return mStatusCode;
    }

    public String getReasonPhrase() {
        return mReasonPhrase;
    }

    /* AOSP rejects status codes outside 100..599 with
     * IllegalArgumentException. */
    public void setStatusCodeAndReasonPhrase(int statusCode, String reasonPhrase) {
        if (statusCode < 100 || statusCode > 599) {
            throw new IllegalArgumentException("statusCode out of range.");
        }
        mStatusCode = statusCode;
        mReasonPhrase = reasonPhrase;
    }

    public Map<String, String> getResponseHeaders() {
        return mResponseHeaders;
    }

    public void setResponseHeaders(Map<String, String> responseHeaders) {
        mResponseHeaders = responseHeaders;
    }

    public InputStream getData() {
        return mData;
    }

    public void setData(InputStream data) {
        mData = data;
    }
}
