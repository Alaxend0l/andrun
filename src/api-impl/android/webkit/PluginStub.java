/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * PluginStub: the deprecated WebKit1 NPAPI plugin view provider.
 * The interface exists for apps that reference it; the fork's
 * WebKit2 engine has no NPAPI plugin subsystem (a genuinely
 * missing subsystem, recorded per D23/D26), so nothing instantiates
 * it and the two view getters are the whole contract.
 */
package android.webkit;

import android.content.Context;
import android.view.View;

public interface PluginStub {

    View getEmbeddedView(int windowPos, Context context);

    View getFullScreenView(int windowPos, Context context);
}
