/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebHistoryItem: one entry of the WebView's back/forward list.
 * AOSP declares it abstract (the native WebView implementation
 * supplies the concrete object); the fork mirrors the abstract
 * public surface exactly - the WebView's Java-side list provides
 * the concrete Adapter.
 */
package android.webkit;

import android.graphics.Bitmap;

public abstract class WebHistoryItem implements Cloneable {

    /* AOSP's constructor is public on the abstract base. */
    public WebHistoryItem() {
    }

    @Override
    protected abstract WebHistoryItem clone();

    public abstract String getUrl();

    public abstract String getTitle();

    @android.annotation.Nullable
    public abstract String getOriginalUrl();

    @android.annotation.Nullable
    public abstract Bitmap getFavicon();

    /* Concrete adapter AOSP keeps inside the WebView implementation
     * (the fork's Java-side history mirror builds these). */
    static class Adapter extends WebHistoryItem {
        private final String mUrl;
        private final String mTitle;

        Adapter(String url, String title) {
            mUrl = url;
            mTitle = title;
        }

        @Override
        public String getUrl() {
            return mUrl;
        }

        @Override
        public String getTitle() {
            return mTitle;
        }

        /* Deviation: WebKit2 reports no separate original URL per
         * item; the load URL is returned. No favicon plumbing in
         * the native glue, so null (Android's pre-icon value). */
        @Override
        @android.annotation.Nullable
        public String getOriginalUrl() {
            return mUrl;
        }

        @Override
        @android.annotation.Nullable
        public Bitmap getFavicon() {
            return null;
        }

        @Override
        protected WebHistoryItem clone() {
            return new Adapter(mUrl, mTitle);
        }
    }
}
