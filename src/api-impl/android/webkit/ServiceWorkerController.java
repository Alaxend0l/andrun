/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * ServiceWorkerController: the app-wide service-worker registrar.
 * AOSP declares it abstract with a private concrete adapter behind
 * getInstance() (the fork's earlier version was a concrete class
 * with a public constructor). The fork's WebView has no
 * service-worker subsystem, so setServiceWorkerClient records the
 * client without effect - a missing subsystem, recorded (D23
 * policy), not faked.
 */
package android.webkit;

public abstract class ServiceWorkerController {

    /* Concrete adapter AOSP keeps private; same role here. */
    private static class Adapter extends ServiceWorkerController {
        private ServiceWorkerWebSettings mSettings;
        private ServiceWorkerClient mClient;

        @Override
        public ServiceWorkerWebSettings getServiceWorkerWebSettings() {
            if (mSettings == null) {
                mSettings = new ServiceWorkerWebSettings.Adapter();
            }
            return mSettings;
        }

        @Override
        public void setServiceWorkerClient(ServiceWorkerClient client) {
            mClient = client;
        }
    }

    private static final ServiceWorkerController sInstance = new Adapter();

    /* AOSP's public constructor is not in the API surface (use
     * getInstance()); kept package-private like the abstract bases
     * elsewhere in the package. */
    ServiceWorkerController() {
    }

    public static ServiceWorkerController getInstance() {
        return sInstance;
    }

    public abstract ServiceWorkerWebSettings getServiceWorkerWebSettings();

    public abstract void setServiceWorkerClient(ServiceWorkerClient client);
}
