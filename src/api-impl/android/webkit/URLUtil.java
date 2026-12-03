package android.webkit;

public class URLUtil {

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

	/**
	 * @return {@code true} if the url is a file: url (AOSP public
	 * static since API 1; the fork had isHttp/isHttps/isContent but
	 * not this one -- WebView's file-URL policy paths call it and
	 * died with NoSuchMethodError, JNI-aborted in
	 * NewStringUTF, once WebKitGTK was enabled).
	 */
	public static boolean isFileUrl(String url) {
		return (null != url)
		    && (url.length() > 7)
		    && url.substring(0, 5).equalsIgnoreCase("file:");
	}

	/**
	 * @return {@code true} if the url is an https: url.
	 */
	public static boolean isHttpsUrl(String url) {
		return (null != url)
		    && (url.length() > 7)
		    && url.substring(0, 8).equalsIgnoreCase("https://");
	}

	public static boolean isHttpUrl(String url) {
		return (null != url)
		    && (url.length() > 6)
		    && url.substring(0, 7).equalsIgnoreCase("http://");
	}

	public static boolean isContentUrl(String url) {
		return url.startsWith("content://");
	}

	public static boolean isValidUrl(String url) {
		if (url == null)
			return false;
		return isHttpUrl(url) || isHttpsUrl(url) || url.startsWith("file://") || url.startsWith("about:")
		    || url.startsWith("data:") || url.startsWith("javascript:");
	}
}
