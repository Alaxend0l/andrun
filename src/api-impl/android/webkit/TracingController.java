/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * TracingController: the process-wide WebView trace controller.
 * AOSP declares it abstract with a private concrete adapter behind
 * getInstance(); the fork mirrors that shape. WebKitGTK's tracing
 * (webkit_web_context_set_enabled_logging_channels) does not map
 * to AOSP's category bitmask and has no OutputStream capture, so
 * start records the config and isTracing reflects it, while stop
 * delivers no trace bytes (a missing capture backend, recorded
 * per D26 - the return value still reports whether a trace was
 * running, as Android's does).
 */
package android.webkit;

import java.io.OutputStream;
import java.util.concurrent.Executor;

public abstract class TracingController {

    /* Concrete adapter AOSP keeps private; same role here. */
    private static class Adapter extends TracingController {
        private TracingConfig mConfig;

        @Override
        public boolean isTracing() {
            return mConfig != null;
        }

        @Override
        public void start(TracingConfig config) {
            mConfig = config;
        }

        @Override
        @android.annotation.Nullable
        public boolean stop(OutputStream out, Executor executor) {
            boolean wasTracing = mConfig != null;
            mConfig = null;
            return wasTracing;
        }
    }

    private static final TracingController sInstance = new Adapter();

    /* AOSP's public constructor is deprecated (use getInstance()). */
    @Deprecated
    public TracingController() {
    }

    @android.annotation.NonNull
    public static TracingController getInstance() {
        return sInstance;
    }

    public abstract boolean isTracing();

    public abstract void start(@android.annotation.NonNull TracingConfig config);

    public abstract boolean stop(@android.annotation.Nullable OutputStream out,
            @android.annotation.NonNull Executor executor);
}
