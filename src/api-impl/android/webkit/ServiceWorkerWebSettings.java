/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * ServiceWorkerWebSettings: the settings object returned by
 * ServiceWorkerController.getServiceWorkerWebSettings(). AOSP
 * declares it abstract (the WebView implementation supplies the
 * concrete object); the fork mirrors that with an internal Adapter
 * and caches the values so the getters answer what the app set -
 * WebKitGTK 6.0 exposes no service-worker store, so the settings
 * have no engine effect (missing subsystem, recorded, D23).
 */
package android.webkit;

public abstract class ServiceWorkerWebSettings {

    /* Concrete adapter AOSP keeps private; same role here. */
    static class Adapter extends ServiceWorkerWebSettings {
        private int mCacheMode = WebSettings.LOAD_DEFAULT;
        private boolean mAllowContentAccess = true;
        private boolean mAllowFileAccess = true;
        private boolean mBlockNetworkLoads;

        @Override
        public void setCacheMode(int mode) {
            mCacheMode = mode;
        }

        @Override
        public int getCacheMode() {
            return mCacheMode;
        }

        @Override
        public void setAllowContentAccess(boolean allow) {
            mAllowContentAccess = allow;
        }

        @Override
        public boolean getAllowContentAccess() {
            return mAllowContentAccess;
        }

        @Override
        public void setAllowFileAccess(boolean allow) {
            mAllowFileAccess = allow;
        }

        @Override
        public boolean getAllowFileAccess() {
            return mAllowFileAccess;
        }

        @Override
        public void setBlockNetworkLoads(boolean flag) {
            mBlockNetworkLoads = flag;
        }

        @Override
        public boolean getBlockNetworkLoads() {
            return mBlockNetworkLoads;
        }
    }

    /* AOSP's constructor is public on the abstract base. */
    public ServiceWorkerWebSettings() {
    }

    public abstract void setCacheMode(int mode);

    public abstract int getCacheMode();

    public abstract void setAllowContentAccess(boolean allow);

    public abstract boolean getAllowContentAccess();

    public abstract void setAllowFileAccess(boolean allow);

    public abstract boolean getAllowFileAccess();

    public abstract void setBlockNetworkLoads(boolean flag);

    public abstract boolean getBlockNetworkLoads();
}
