package android.view;

import android.R;
import android.app.ActionBar;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.transition.Transition;
import android.widget.FrameLayout;
import android.widget.Toolbar;

public class Window {
	public static final int FEATURE_OPTIONS_PANEL = 0;
	public static final int FEATURE_NO_TITLE = 1;

	public ViewTreeObserver view_tree_observer = null;
	private WindowManager.LayoutParams params = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, 0, 0, 0);

	public static interface Callback {
		public void onContentChanged();

		public abstract boolean onCreatePanelMenu(int featureId, Menu menu);

		public View onCreatePanelView(int featureId);

		public boolean onPreparePanel(int featureId, View view, Menu menu);

		public boolean onMenuItemSelected(int featureId, MenuItem item);

		public void onPanelClosed(int featureId, Menu menu);

		public boolean onMenuOpened(int featureId, Menu menu);
	}

	public static interface OnFrameMetricsAvailableListener {}

	public long native_window;
	private ViewGroup decorView;
	private Toolbar actionBarView;
	private ActionBar actionBar;

	private Window.Callback callback;
	private Context context;

	public Window(Context context, Window.Callback callback) {
		this.callback = callback;
		this.context = context;
		decorView = new FrameLayout(context);
		// DecorView grabs all touch events and propagates them in Java
		decorView.native_registerTouchEventPropagation(decorView.widget);
		decorView.setId(android.R.id.content);
		// Element-addressed interaction (harness): registers this window's
		// view tree for the gated ATL_ELEMENT_DUMP=DIR dump; no-op unless
		// the env var is set (android.atl.ATLElementDump).
		android.atl.ATLElementDump.register(decorView);
	}

	public void set_native_window(long native_window) {
		this.native_window = native_window;
		set_jobject(native_window, this);
	}

	public void addFlags(int flags) {
		setFlags(flags, flags);
	}

	public void setFlags(int flags, int mask) {
		// AOSP Window.setFlags updates mWindowAttributes.flags the same way.
		params.flags = (params.flags & ~mask) | (flags & mask);
		decorView.setKeepScreenOn((params.flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0);
	}

	public void clearFlags(int flags) {
		setFlags(0, flags);
	}

	public final Callback getCallback() {
		return this.callback;
	}
	public void setCallback(Window.Callback callback) {
		this.callback = callback;
	}

	public void setContentView(View view) {
		ensureWindowBackground();
		decorView.removeAllViews();
		decorView.addView(view);
	}

	public void setContentView(int layoutResID) {
		ensureWindowBackground();
		decorView.removeAllViews();
		// AOSP's PhoneWindow inflates the layout into its content ViewGroup with
		// attachToRoot=true. Inflating with a null parent instead, as this used to
		// do, breaks layouts whose root is <merge>: such a layout has no View of
		// its own, its children are only representable once a parent is known.
		// ATL's decor has no action-bar/title slots, so the content ViewGroup is
		// the decor FrameLayout itself (the one with android.R.id.content).
		LayoutInflater.from(context).inflate(layoutResID, decorView, true);
	}

	private void ensureWindowBackground() {
		if (decorView.getBackground() == null) {
			TypedArray ta = context.obtainStyledAttributes(new int[] {R.attr.windowBackground});
			if (ta.hasValue(0))
				setBackgroundDrawable(ta.getDrawable(0));
			ta.recycle();
		}
	}

	public boolean superDispatchKeyEvent(KeyEvent event) {
		/* AOSP PhoneWindow.superDispatchKeyEvent dispatches into the decor
		 * view; the fork's Window is concrete and holds the decor view
		 * directly. ATL's real key input comes from GTK straight to the
		 * focused widget's View.dispatchKeyEvent (api-impl-jni/widgets/
		 * WrapperWidget.c), so this chain matters for apps that route key
		 * events through an Activity themselves. Known gap: the fork's
		 * ViewGroup.dispatchKeyEvent does not fall through to focused
		 * children (AOSP ViewGroup dispatches to mFocused first), so only
		 * the decor view itself sees the event here. */
		return decorView != null && decorView.dispatchKeyEvent(event);
	}

	public View getDecorView() {
		return decorView;
	}

	public void takeInputQueue(InputQueue.Callback callback) {
		take_input_queue(native_window, callback, new InputQueue());
	}

	public boolean requestFeature(int featureId) {
		/* No window feature can be granted: ATL's window is a GTK window
		 * whose decorations, focus ring and title come from GTK/the window
		 * manager, and the fork has no PhoneWindow-style feature flags that
		 * change the decor (FEATURE_NO_TITLE, FEATURE_ACTION_BAR ...). The
		 * action bar that Window.getActionBar() hands out is built
		 * regardless of a request. So "not supported" is the honest answer
		 * and callers fall back the way they do on a window that lacks the
		 * feature (queue item 208, reached from Activity.requestWindowFeature,
		 * which now delegates here instead of answering in the Activity). */
		return false;
	}

	public View findViewById(int id) {
		if (id == com.android.internal.R.id.action_bar)
			return getActionBarView();
		return decorView.findViewById(id);
	}

	/*
	 * ATL's decor is a single content FrameLayout: it has no action-bar slot, so
	 * the bar is represented by the framework Toolbar kept here (Window used to
	 * hand out a new Toolbar per findViewById call instead).
	 */
	private Toolbar getActionBarView() {
		if (actionBarView == null) {
			actionBarView = new Toolbar(context);
		}
		return actionBarView;
	}

	public ActionBar getActionBar() {
		if (actionBar == null) {
			// AOSP only creates an action bar for themes with windowActionBar set.
			// ATL follows that, but treats "not set by the theme" as "yes", which is
			// what every platform theme does; only an explicit windowActionBar=false
			// turns the bar off.
			TypedArray ta = context.obtainStyledAttributes(new int[] {R.attr.windowActionBar});
			boolean enabled = !ta.hasValue(0) || ta.getBoolean(0, true);
			ta.recycle();
			if (!enabled)
				return null;
			actionBar = new ActionBar(context, getActionBarView());
		}
		return actionBar;
	}

	public View peekDecorView() {
		// AOSP returns the decor view once it exists; ATL builds it in the
		// Window constructor, so it always does.
		return decorView;
	}

	public WindowManager.LayoutParams getAttributes() {
		return params;
	}

	public void setBackgroundDrawable(Drawable drawable) {
		// HACK: disable transparent background for WhatsApp dialogs
		// For some unknown reason, the language picker in WhatsApp doesn't render the BottomSheet background currently.
		if (!"com.whatsapp".equals(context.getPackageName()))
			remove_gtk_background(native_window);
		decorView.setBackgroundDrawable(drawable);
	}

	public void setAttributes(WindowManager.LayoutParams params) {
		if (params.screenBrightness != -1)
			set_screen_brightness(params.screenBrightness);
		this.params = params;
		setLayout(params.width, params.height);
	}

	public void takeSurface(SurfaceHolder.Callback2 callback) {}

	/* AOSP PhoneWindow keeps these on the window attributes/decor:
	 * the fork's getters returned hard-coded 0xFFFF0000 (red!) and
	 * 0xFF888888 no matter what was set (kind=empty setters). Stored
	 * now; AOSP's default is the semi-transparent 0x01000000
	 * ("user") placeholder. **gap: ATL has no status/nav bar to
	 * paint** (host decorations), so the value round-trips without
	 * being drawn (D26). */
	private int statusBarColor = 0x01000000;
	private int navigationBarColor = 0x01000000;
	private boolean decorFitsSystemWindows = true;   // AOSP default
	private boolean statusBarContrastEnforced = true;
	private boolean navigationBarContrastEnforced = true;
	private Transition enterTransition;
	private Transition exitTransition;
	private Transition returnTransition;
	private Transition sharedElementEnterTransition;
	private Transition sharedElementReturnTransition;
	private Transition sharedElementExitTransition;
	private Transition sharedElementReenterTransition;

	public void setStatusBarColor(int color) {
		statusBarColor = color;
	}

	public void setNavigationBarColor(int color) {
		navigationBarColor = color;
	}

	public void setFormat(int format) {}

	public void setLayout(int width, int height) {
		params.width = width;
		params.height = height;
		set_layout(native_window, width, height);
	}

	public WindowManager getWindowManager() {
		return new WindowManagerImpl();
	}

	/* AOSP writes mAttributes.softInputMode / params.gravity on the
	 * window attributes; the layout params here are the fork's
	 * equivalent, so the values are stored on them (round-trip for
	 * apps reading their own window config back). */
	public void setSoftInputMode(int dummy) {
		params.softInputMode = dummy;
	}

	public int getNavigationBarColor() {
		return navigationBarColor;
	}

	public void setBackgroundDrawableResource(int resId) {
		setBackgroundDrawable(context.getDrawable(resId));
	}

	public int getStatusBarColor() { return statusBarColor; }

	public Context getContext() {
		return context;
	}

	public boolean hasFeature(int featureId) {
		return false;
	}

	/* Volume-control stream (queue item 266): AOSP's PhoneWindow keeps
	 * this and its key handling routes the hardware volume keys to it.
	 * Stored and read back now, so the pair round-trips; **gap: ATL has
	 * no Android-side volume-key routing** (audio comes from the host, so
	 * nothing consumes the stream type). AOSP's default is
	 * AudioManager.USE_DEFAULT_STREAM_TYPE (-1), which the fork does not
	 * declare as a constant. */
	private int atl_volume_control_stream = -1 /* USE_DEFAULT_STREAM_TYPE */;

	public void setVolumeControlStream(int streamType) {
		atl_volume_control_stream = streamType;
	}

	public int getVolumeControlStream() {
		return atl_volume_control_stream;
	}

	public void setTitle(CharSequence title) {
		set_title(native_window, title != null ? title.toString() : context.getPackageName());
	}

	/* AOSP returns the Transition the app set (null when unset); the
	 * fork handed out a fresh empty object on every call, so identity
	 * checks and get+configure patterns got a throwaway. */
	public Transition getSharedElementEnterTransition() {
		return sharedElementEnterTransition;
	}

	public void setSharedElementExitTransition(Transition transition) {
		sharedElementExitTransition = transition;
	}

	public void setSharedElementReenterTransition(Transition transition) {
		sharedElementReenterTransition = transition;
	}

	public void setSharedElementReturnTransition(Transition transition) {
		sharedElementReturnTransition = transition;
	}

	public Transition getSharedElementExitTransition() {
		return sharedElementExitTransition;
	}

	public Transition getSharedElementReenterTransition() {
		return sharedElementReenterTransition;
	}

	public void setExitTransition(Transition transition) {
		exitTransition = transition;
	}

	public void setReturnTransition(Transition transition) {
		returnTransition = transition;
	}

	public void setEnterTransition(Transition transition) {
		enterTransition = transition;
	}

	/* AOSP writes params.gravity on the window attributes; the fork's
	 * LayoutParams are the equivalent storage (no getGravity getter
	 * in AOSP Window; layout itself stays GTK-side). */
	public void setGravity(int gravity) {
		params.gravity = gravity;
	}

	public void setDecorFitsSystemWindows(boolean fits) {
		decorFitsSystemWindows = fits;
	}

	public WindowInsetsController getInsetsController() {
		return new InsetsController();
	}

	public void setStatusBarContrastEnforced(boolean enforced) {
		statusBarContrastEnforced = enforced;
	}

	/* AOSP keeps the enforced flags and the enter/exit/shared-element
	 * Transitions on the Window and returns the same objects back;
	 * the setters were empty and the getters constants. */
	public void setNavigationBarContrastEnforced(boolean enforced) {
		navigationBarContrastEnforced = enforced;
	}

	public void setSharedElementEnterTransition(Transition transition) {
		sharedElementEnterTransition = transition;
	}

	/* AOSP returns the Transition the app set (null when unset), not a
	 * fresh object. */
	public Transition getEnterTransition() {
		return enterTransition;
	}

	public Transition getExitTransition() {
		return exitTransition;
	}

	public Transition getReturnTransition() {
		return returnTransition;
	}

	public Transition getSharedElementReturnTransition() {
		return sharedElementReturnTransition;
	}

	/* AOSP keeps both on the window attributes (mAttributes.
	 * windowAnimations / mAttributes.dimAmount); the fork's
	 * LayoutParams are the equivalent storage. */
	public void setWindowAnimations(int resId) {
		params.windowAnimations = resId;
	}

	public void setDimAmount(float dimAmount) {
		params.dimAmount = dimAmount;
	}

	/* Close-on-touch-outside (queue item 289): AOSP keeps it on the
	 * window (mCloseOnTouchOutside, default false) for its decor's
	 * outside-touch handler to finish the activity;
	 * Activity.setFinishOnTouchOutside is a pass-through to this. ATL
	 * receives no outside-window touches at all (**gap:
	 * outside-touch dispatch**), so the flag is stored as API state with
	 * no consumer. */
	private boolean atl_close_on_touch_outside = false;

	public void setCloseOnTouchOutside(boolean close) {
		atl_close_on_touch_outside = close;
	}

	private native void set_title(long native_window, String title);
	public native void take_input_queue(long native_window, InputQueue.Callback callback, InputQueue queue);
	public native void set_layout(long native_window, int width, int height);
	private static native void set_jobject(long ptr, Window obj);
	private native void remove_gtk_background(long native_window);
	private native void set_screen_brightness(float brightness);
}
