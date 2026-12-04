/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * PermissionRequest: the media-capture permission handle of
 * WebChromeClient.onPermissionRequest. AOSP declares it abstract
 * (its WebView implementation supplies the concrete object natively);
 * the fork mirrors the abstract public surface, constants included.
 * The fork's WebView does not surface getUserMedia prompts yet, so
 * the callback never fires - the class and RESOURCE_* constants
 * exist so app code compiles (D27).
 */
package android.webkit;

import android.net.Uri;

public abstract class PermissionRequest {

    public static final String RESOURCE_AUDIO_CAPTURE = "android.webkit.resource.AUDIO_CAPTURE";
    public static final String RESOURCE_VIDEO_CAPTURE = "android.webkit.resource.VIDEO_CAPTURE";
    public static final String RESOURCE_PROTECTED_MEDIA_ID = "android.webkit.resource.PROTECTED_MEDIA_ID";
    public static final String RESOURCE_MIDI_SYSEX = "android.webkit.resource.MIDI_SYSEX";

    public PermissionRequest() {
    }

    public abstract Uri getOrigin();

    public abstract String[] getResources();

    public abstract void grant(String[] resources);

    public abstract void deny();
}
