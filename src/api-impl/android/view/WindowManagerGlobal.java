package android.view;

import java.util.ArrayList;

public class WindowManagerGlobal {

	// Hidden AOSP field: the process-wide list of top-level Views, parallel
	// to mRoots/mParams. Hidden-API readers reflect it by name (LeakCanary's
	// WindowManagerSpy failed with 'No field mViews in class
	// Landroid/view/WindowManagerGlobal;', AnkiDroid run anki-b1 log:469).
	// ATL keeps one window per Activity itself; the list stays empty, which
	// is what Android reports for a process with no windows added yet.
	public final ArrayList<View> mViews = new ArrayList<>();

	public static WindowManagerGlobal getInstance() {
		return new WindowManagerGlobal();
	}
}
