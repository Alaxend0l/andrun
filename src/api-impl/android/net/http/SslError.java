/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * SslError: the certificate-error bundle WebViewClient.onReceivedSslError
 * hands apps. Same public surface as Android's android.net.http.SslError:
 * the SSL_* constants, the four constructors, and the error list behind
 * addError/hasError/getPrimaryError. Implemented over plain Java
 * (AOSP's version is a thin JNI wrapper over its native error vector;
 * behaviour is identical, so no fork deviation).
 */
package android.net.http;

import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

public class SslError {

    public static final int SSL_NOTYETVALID = 0;
    public static final int SSL_EXPIRED = 1;
    public static final int SSL_IDMISMATCH = 2;
    public static final int SSL_UNTRUSTED = 3;
    public static final int SSL_DATE_INVALID = 4;
    public static final int SSL_INVALID = 5;

    @Deprecated
    public static final int SSL_MAX_ERROR = 6;

    private final int mPrimaryError;
    private final List<Integer> mErrors = new ArrayList<Integer>();
    private final SslCertificate mCertificate;
    private final String mUrl;

    @Deprecated
    public SslError(int error, SslCertificate certificate) {
        this(error, certificate, null);
    }

    @Deprecated
    public SslError(int error, X509Certificate certificate) {
        this(error, new SslCertificate(certificate), null);
    }

    public SslError(int error, SslCertificate certificate, String url) {
        mPrimaryError = error;
        mCertificate = certificate;
        mUrl = url;
        mErrors.add(Integer.valueOf(error));
    }

    public SslError(int error, X509Certificate certificate, String url) {
        this(error, new SslCertificate(certificate), url);
    }

    /* AOSP: append to the list; false when already present. */
    public boolean addError(int error) {
        if (hasError(error)) {
            return false;
        }
        mErrors.add(Integer.valueOf(error));
        return true;
    }

    public boolean hasError(int error) {
        return mErrors.contains(Integer.valueOf(error));
    }

    public int getPrimaryError() {
        return mPrimaryError;
    }

    public SslCertificate getCertificate() {
        return mCertificate;
    }

    public String getUrl() {
        return mUrl;
    }
}
