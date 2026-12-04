/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * ClientCertRequest: the client-certificate challenge handle of
 * WebViewClient.onReceivedClientCertRequest. AOSP declares it
 * abstract (its WebView implementation supplies the concrete
 * subclass); the fork mirrors the abstract public surface exactly.
 */
package android.webkit;

import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

public abstract class ClientCertRequest {

    /* AOSP's constructor is package-private. */
    ClientCertRequest() {
    }

    public abstract void cancel();

    /* AOSP defaults the WebView's own handling when the app ignores
     * the request; abstract here like AOSP declares it. */
    public abstract void ignore();

    public abstract void proceed(PrivateKey privateKey, X509Certificate[] chain);

    public abstract String getHost();

    public abstract int getPort();

    @android.annotation.Nullable
    public abstract Principal[] getPrincipals();

    @android.annotation.Nullable
    public abstract String[] getKeyTypes();
}
