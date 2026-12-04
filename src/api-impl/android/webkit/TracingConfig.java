/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * TracingConfig: the WebView trace configuration (predefined
 * category bitmask, custom category list, recording mode) with
 * AOSP's CATEGORIES_ and RECORD_ constants and the nested Builder.
 * Plain value holder - the fork's TracingController has no
 * WebKitGTK tracing backend to feed, but the config object itself
 * behaves exactly as Android's (no deviation).
 */
package android.webkit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class TracingConfig {

    public static final int CATEGORIES_NONE = 0;
    public static final int CATEGORIES_ALL = 1;
    public static final int CATEGORIES_ANDROID_WEBVIEW = 2;
    public static final int CATEGORIES_WEB_DEVELOPER = 4;
    public static final int CATEGORIES_INPUT_LATENCY = 8;
    public static final int CATEGORIES_RENDERING = 16;
    public static final int CATEGORIES_JAVASCRIPT_AND_RENDERING = 32;
    public static final int CATEGORIES_FRAME_VIEWER = 64;

    public static final int RECORD_UNTIL_FULL = 0;
    public static final int RECORD_CONTINUOUSLY = 1;

    private final List<String> mCustomIncludedCategories;
    private final int mPredefinedCategories;
    private final int mTracingMode;

    TracingConfig(Builder builder) {
        mCustomIncludedCategories = java.util.Collections.unmodifiableList(
                new ArrayList<String>(builder.mCustomIncludedCategories));
        mPredefinedCategories = builder.mPredefinedCategories;
        mTracingMode = builder.mTracingMode;
    }

    @android.annotation.NonNull
    public List<String> getCustomIncludedCategories() {
        return mCustomIncludedCategories;
    }

    public int getPredefinedCategories() {
        return mPredefinedCategories;
    }

    public int getTracingMode() {
        return mTracingMode;
    }

    public static class Builder {

        private final List<String> mCustomIncludedCategories = new ArrayList<String>();
        private int mPredefinedCategories = CATEGORIES_NONE;
        private int mTracingMode = RECORD_UNTIL_FULL;

        public Builder() {
        }

        public Builder addCategories(int... predefinedCategories) {
            for (int category : predefinedCategories) {
                mPredefinedCategories |= category;
            }
            return this;
        }

        public Builder addCategories(String... customCategories) {
            for (String category : customCategories) {
                mCustomIncludedCategories.add(category);
            }
            return this;
        }

        public Builder addCategories(Collection<String> customCategories) {
            mCustomIncludedCategories.addAll(customCategories);
            return this;
        }

        public Builder setTracingMode(int tracingMode) {
            mTracingMode = tracingMode;
            return this;
        }

        public TracingConfig build() {
            return new TracingConfig(this);
        }
    }
}
