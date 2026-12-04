/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * SslCertificate, written for the fork the way the other api-impl
 * classes are: same public API surface as Android's
 * android.net.http.SslCertificate. It is the certificate handle
 * WebViewClient.onReceivedSslError hands to apps inside SslError, so
 * it must exist and carry the identity fields.
 *
 * AOSP backs this with its native OpenSSL X509 wrapper; WebKitGTK's
 * certificate lives in the network process, so this implementation
 * wraps java.security.cert.X509Certificate and parses the DName
 * fields out of the X500Principal's RFC 2253 string (CN=, O=, OU=).
 * Deviation: the parse is best-effort on the escaped-comma rules;
 * AOSP's ASN.1 extractor is exact. The deprecated String/Date
 * constructors keep the given values verbatim, matching AOSP.
 * saveState/restoreState use this class's own Bundle keys (AOSP's
 * key names are private and never exchanged across processes here).
 */
package android.net.http;

import android.os.Bundle;
import java.security.cert.X509Certificate;
import java.util.Date;

public class SslCertificate {

    /* Nested DName: one distinguished name with the CN/O/OU parts. */
    public static class DName {
        private final String mDName;

        public DName(String dn) {
            mDName = dn;
        }

        public String getDName() {
            return mDName;
        }

        /* AOSP returns null when the part is absent. */
        public String getCName() {
            return part("CN");
        }

        public String getOName() {
            return part("O");
        }

        public String getUName() {
            return part("OU");
        }

        /* Scan the RFC 2253 "CN=x,O=y,OU=z" string for a key.
         * Deviation: no quote/escape state machine, so a quoted
         * value containing "O=" could confuse the split; AOSP parses
         * the DER. */
        private String part(String key) {
            if (mDName == null) {
                return null;
            }
            String prefix = key + "=";
            int at = 0;
            while (at <= mDName.length()) {
                int comma = mDName.indexOf(',', at);
                String rdn = comma < 0 ? mDName.substring(at) : mDName.substring(at, comma);
                String trimmed = rdn.trim();
                if (trimmed.regionMatches(true, 0, prefix, 0, prefix.length())) {
                    return trimmed.substring(prefix.length());
                }
                if (comma < 0) {
                    break;
                }
                at = comma + 1;
            }
            return null;
        }
    }

    private final DName mIssuedTo;
    private final DName mIssuedBy;
    private final Date mValidNotBefore;
    private final Date mValidNotAfter;
    private final X509Certificate mX509;

    /* AOSP's primary constructor: derive the names and dates from
     * the parsed certificate. */
    public SslCertificate(X509Certificate x509) {
        mX509 = x509;
        mIssuedTo = new DName(x509.getSubjectX500Principal().getName());
        mIssuedBy = new DName(x509.getIssuerX500Principal().getName());
        mValidNotBefore = x509.getNotBefore();
        mValidNotAfter = x509.getNotAfter();
    }

    /* Deprecated AOSP forms keep the strings/dates verbatim (no
     * X509Certificate behind them; getX509Certificate() then returns
     * null, as in AOSP). */
    @Deprecated
    public SslCertificate(String issuedTo, String issuedBy,
            String validNotBefore, String validNotAfter) {
        mX509 = null;
        mIssuedTo = new DName(issuedTo);
        mIssuedBy = new DName(issuedBy);
        /* Deviation: AOSP keeps the raw strings for the deprecated
         * getters and a parsed Date for the Date getters; without
         * AOSP's DateFormatter the dates are unparsed (null). */
        mValidNotBefore = null;
        mValidNotAfter = null;
        mLegacyNotBefore = validNotBefore;
        mLegacyNotAfter = validNotAfter;
    }

    @Deprecated
    public SslCertificate(String issuedTo, String issuedBy,
            Date validNotBefore, Date validNotAfter) {
        mX509 = null;
        mIssuedTo = new DName(issuedTo);
        mIssuedBy = new DName(issuedBy);
        mValidNotBefore = validNotBefore;
        mValidNotAfter = validNotAfter;
        /* Deviation: AOSP formats these with its private DateFormatter;
         * Date.toString() is the fork's stand-in. */
        mLegacyNotBefore = validNotBefore != null ? validNotBefore.toString() : null;
        mLegacyNotAfter = validNotAfter != null ? validNotAfter.toString() : null;
    }

    private String mLegacyNotBefore;
    private String mLegacyNotAfter;

    public DName getIssuedTo() {
        return mIssuedTo;
    }

    public DName getIssuedBy() {
        return mIssuedBy;
    }

    @Deprecated
    public String getValidNotBefore() {
        if (mLegacyNotBefore == null && mValidNotBefore != null) {
            return mValidNotBefore.toString();
        }
        return mLegacyNotBefore;
    }

    @Deprecated
    public String getValidNotAfter() {
        if (mLegacyNotAfter == null && mValidNotAfter != null) {
            return mValidNotAfter.toString();
        }
        return mLegacyNotAfter;
    }

    public Date getValidNotBeforeDate() {
        return mValidNotBefore;
    }

    public Date getValidNotAfterDate() {
        return mValidNotAfter;
    }

    @android.annotation.Nullable
    public X509Certificate getX509Certificate() {
        return mX509;
    }

    /* AOSP's Parcelable-ish Bundle round-trip; the key names are
     * this fork's own (never exchanged across processes). */
    public static Bundle saveState(SslCertificate certificate) {
        Bundle state = new Bundle();
        state.putString("issuedTo", certificate.mIssuedTo.getDName());
        state.putString("issuedBy", certificate.mIssuedBy.getDName());
        if (certificate.mValidNotBefore != null) {
            state.putLong("notBefore", certificate.mValidNotBefore.getTime());
        }
        if (certificate.mValidNotAfter != null) {
            state.putLong("notAfter", certificate.mValidNotAfter.getTime());
        }
        return state;
    }

    public static SslCertificate restoreState(Bundle bundle) {
        return new SslCertificate(bundle, null);
    }

    /* Internal: rebuild from a saveState() Bundle. */
    private SslCertificate(Bundle bundle, Void marker) {
        mX509 = null;
        mIssuedTo = new DName(bundle.getString("issuedTo"));
        mIssuedBy = new DName(bundle.getString("issuedBy"));
        long notBefore = bundle.getLong("notBefore", -1);
        long notAfter = bundle.getLong("notAfter", -1);
        mValidNotBefore = notBefore >= 0 ? new Date(notBefore) : null;
        mValidNotAfter = notAfter >= 0 ? new Date(notAfter) : null;
        mLegacyNotBefore = mValidNotBefore != null ? mValidNotBefore.toString() : null;
        mLegacyNotAfter = mValidNotAfter != null ? mValidNotAfter.toString() : null;
    }
}
