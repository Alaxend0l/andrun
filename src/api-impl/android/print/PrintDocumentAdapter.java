/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * PrintDocumentAdapter: the layout/write adapter
 * WebView.createPrintDocumentAdapter hands to the print framework.
 * AOSP declares it abstract with the nested LayoutResultCallback /
 * WriteResultCallback bases; the fork mirrors the abstract public
 * surface (PrintDocumentInfo and PageRange/CancellationSignal are
 * the fork's own adjacent classes). The fork has no print job
 * manager yet, so the default onStart/onFinish/onDestroy hooks are
 * no-ops like AOSP's - the class exists so WebView's @NonNull
 * createPrintDocumentAdapter can return a real instance (D27).
 */
package android.print;

import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;

public abstract class PrintDocumentAdapter {

    public PrintDocumentAdapter() {
    }

    public abstract void onLayout(PrintAttributes oldAttributes,
            PrintAttributes newAttributes, CancellationSignal cancellationSignal,
            LayoutResultCallback callback, android.os.Bundle extras);

    public abstract void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
            CancellationSignal cancellationSignal, WriteResultCallback callback);

    public void onStart() {
    }

    public void onFinish() {
    }

    public void onLayoutCancelled() {
    }

    public void onLayoutFailed(CharSequence error) {
    }

    public void onLayoutFinished(PrintDocumentInfo newDocumentInfo,
            boolean contentChanged) {
    }

    /* AOSP's nested result callbacks: abstract bases with the
     * protected constructor and the public finish calls. */
    public static abstract class LayoutResultCallback {
        protected LayoutResultCallback() {
        }

        public abstract void onLayoutFinished(PrintDocumentInfo info, boolean changed);

        public abstract void onLayoutFailed(CharSequence error);

        public abstract void onLayoutCancelled();

        public void onFinish() {
        }
    }

    public static abstract class WriteResultCallback {
        protected WriteResultCallback() {
        }

        public abstract void onWriteFinished(PageRange[] pages);

        public abstract void onWriteFailed(CharSequence error);

        public abstract void onWriteCancelled();

        public void onFinish() {
        }
    }
}
