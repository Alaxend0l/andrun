/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * SafeBrowsingResponse: the decision handle of WebViewClient
 * .onSafeBrowsingHit. AOSP declares it abstract (its SafeBrowsing
 * service supplies the concrete object); the fork has no
 * SafeBrowsing service to raise the callback, but the class must
 * exist with the full surface for apps that type against it (D27).
 */
package android.webkit;

public abstract class SafeBrowsingResponse {

    @Deprecated
    public SafeBrowsingResponse() {
    }

    public abstract void proceed(boolean showInterstitial);

    public abstract void showInterstitial(boolean proceedInstead);

    public abstract void backToSafety(boolean showInterstitial);
}
