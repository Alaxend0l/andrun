/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * GeolocationPermissions: the global allow-list behind
 * WebChromeClient.onGeolocationPermissionsShowPrompt. Same surface as
 * Android's android.webkit.GeolocationPermissions: the singleton
 * getInstance(), allow/clear/clearAll/getAllowed/getOrigins over a
 * persisted-by-process set, and the nested Callback the chrome
 * answers with.
 * Deviation: AOSP persists this list in the WebView's native
 * storage; the fork keeps it in memory only (a fresh process starts
 * empty). WebKitGTK's geolocation prompt path is the
 * ATL_UGLY_ENABLE_LOCATION opt-in, so on real devices the callback
 * rarely fires - the declarations exist so apps compile and the
 * list behaves correctly when they drive it.
 */
package android.webkit;

import java.util.HashSet;
import java.util.Set;

public class GeolocationPermissions {

    /* The chrome answers the prompt with this. */
    public static interface Callback {
        void invoke(String origin, boolean allow, boolean retain);
    }

    private static final GeolocationPermissions sInstance = new GeolocationPermissions();

    /* AOSP's constructor is package-private (only getInstance()). */
    GeolocationPermissions() {
    }

    public static GeolocationPermissions getInstance() {
        return sInstance;
    }

    public void allow(String origin) {
        mAllowed.add(origin);
    }

    public void clear(String origin) {
        mAllowed.remove(origin);
    }

    public void clearAll() {
        mAllowed.clear();
    }

    public void getAllowed(String origin, ValueCallback<Boolean> callback) {
        if (callback != null) {
            callback.onReceiveValue(Boolean.valueOf(mAllowed.contains(origin)));
        }
    }

    public void getOrigins(ValueCallback<Set<String>> callback) {
        if (callback != null) {
            callback.onReceiveValue(new HashSet<String>(mAllowed));
        }
    }

    private final Set<String> mAllowed = new HashSet<String>();
}
