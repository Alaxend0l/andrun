/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * URLUtil: the static URL classification helpers apps and the
 * WebView glue call. Full AOSP API 33 surface (the fork had the
 * http/https/file/content predicates and guessFileName but lacked
 * isAboutUrl/isAssetUrl/isDataUrl/isJavaScriptUrl/isNetworkUrl,
 * stripAnchor, the deprecated guessUrl/decode and
 * composeSearchUrl - every missing one a NoSuchMethodError).
 * Predicates follow AOSP's exact prefix/length rules; guessUrl is
 * AOSP's "add http:// if the string is not already a valid URL";
 * composeSearchUrl appends the query with ?/& like AOSP. No fork
 * deviation (pure string logic, as in Android).
 */
package android.webkit;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class URLUtil {

    public URLUtil() {
    }

    public static boolean isHttpUrl(String url) {
        return (null != url)
            && (url.length() > 6)
            && url.substring(0, 7).equalsIgnoreCase("http://");
    }

    public static boolean isHttpsUrl(String url) {
        return (null != url)
            && (url.length() > 7)
            && url.substring(0, 8).equalsIgnoreCase("https://");
    }

    public static boolean isNetworkUrl(String url) {
        return isHttpUrl(url) || isHttpsUrl(url);
    }

    public static boolean isFileUrl(String url) {
        return (null != url)
            && (url.length() > 7)
            && url.substring(0, 5).equalsIgnoreCase("file:");
    }

    public static boolean isContentUrl(String url) {
        return (null != url)
            && (url.length() > 10)
            && url.substring(0, 10).equalsIgnoreCase("content://");
    }

    /* AOSP: "about:" prefix (about:blank and friends). */
    public static boolean isAboutUrl(String url) {
        return (null != url)
            && (url.length() > 6)
            && url.substring(0, 6).equalsIgnoreCase("about:");
    }

    public static boolean isAssetUrl(String url) {
        return (null != url)
            && (url.length() > 19)
            && url.substring(0, 19).equalsIgnoreCase("file:///android_asset/");
    }

    public static boolean isDataUrl(String url) {
        return (null != url)
            && (url.length() > 5)
            && url.substring(0, 5).equalsIgnoreCase("data:");
    }

    public static boolean isJavaScriptUrl(String url) {
        return (null != url)
            && (url.length() > 11)
            && url.substring(0, 11).equalsIgnoreCase("javascript:");
    }

    public static boolean isValidUrl(String url) {
        if (url == null) {
            return false;
        }
        return isHttpUrl(url) || isHttpsUrl(url) || url.startsWith("file://")
            || url.startsWith("about:") || url.startsWith("data:")
            || url.startsWith("javascript:");
    }

    /* AOSP deprecated: returns the URL as-is if valid, else tries
     * prefixing "http://" and returns that if valid, else null. */
    @Deprecated
    public static String guessUrl(String url) {
        String urlWithScheme = null;
        if (isValidUrl(url)) {
            urlWithScheme = url;
        } else if (isValidUrl("http://" + url)) {
            urlWithScheme = "http://" + url;
        }
        return urlWithScheme;
    }

    /* AOSP deprecated: UTF-8 decode of raw bytes. */
    @Deprecated
    public static String decode(byte[] utf8) throws UnsupportedEncodingException {
        return new String(utf8, "UTF-8");
    }

    /* AOSP: drop the anchor fragment (#...). */
    public static String stripAnchor(String url) {
        int anchorIndex = url.indexOf('#');
        if (anchorIndex >= 0) {
            url = url.substring(0, anchorIndex);
        }
        return url;
    }

    /* AOSP: engineUrl + (first '?' ? '&' : '?') + searchParamKey
     * + '=' + url-encoded query. */
    public static String composeSearchUrl(String query, String engineUrl,
            String searchParamKey) {
        String separator = (engineUrl.indexOf('?') >= 0) ? "&" : "?";
        try {
            return engineUrl + separator + searchParamKey + "="
                + URLEncoder.encode(query, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return engineUrl + separator + searchParamKey + "=" + query;
        }
    }

    public static String guessFileName(String url, String contentDisposition, String mimeType) {
        /* AOSP: consult Content-Disposition's filename= first, else
         * the URL path tail, then append the MIME's extension
         * (MimeTypeMap) when the name lacks one. The old version
         * took only the path tail -- fine for crash-free, wrong for
         * real downloads (found once WebView downloads ran). */
        if (contentDisposition != null) {
            for (String part : contentDisposition.split(";")) {
                String p = part.trim();
                if (p.toLowerCase().startsWith("filename=")) {
                    String name = p.substring("filename=".length()).trim();
                    if (name.startsWith("\"") && name.endsWith("\"") && name.length() > 1)
                        name = name.substring(1, name.length() - 1);
                    if (!name.isEmpty())
                        return name;
                }
            }
        }
        String filename = url;
        int frag = filename.indexOf('#');
        if (frag >= 0)
            filename = filename.substring(0, frag);
        int query = filename.indexOf('?');
        if (query >= 0)
            filename = filename.substring(0, query);
        filename = filename.substring(filename.lastIndexOf('/') + 1);
        if (filename.isEmpty())
            filename = "download";
        if (mimeType != null && !mimeType.isEmpty() && filename.indexOf('.') < 0) {
            String ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType);
            if (ext != null)
                filename = filename + "." + ext;
        }
        return filename;
    }
}
