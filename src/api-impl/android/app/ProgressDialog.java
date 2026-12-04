package android.app;

import android.content.Context;

public class ProgressDialog extends AlertDialog {

	public ProgressDialog(Context context) {
		super(context, 0);
	}

	public ProgressDialog(Context context, int themeResId) {
		super(context, themeResId);
	}

	public void setIndeterminate(boolean indeterminate) {}

	public void setProgressStyle(int style) {}

	public void setProgress(int progress) {}

	public void setMax(int max) {}

	public static ProgressDialog show(Context context, CharSequence title, CharSequence message) {
		return show(context, title, message, false);
	}

	public static ProgressDialog show(Context context, CharSequence title, CharSequence message, boolean indeterminate) {
		return show(context, title, message, indeterminate, false, null);
	}

	public static ProgressDialog show(Context context, CharSequence title, CharSequence message, boolean indeterminate, boolean cancelable) {
		return show(context, title, message, indeterminate, cancelable, null);
	}

	public static ProgressDialog show(Context context, CharSequence title, CharSequence message, boolean indeterminate, boolean cancelable, OnCancelListener cancelListener) {
		/* AOSP (ProgressDialog.show): build the dialog, apply title/message,
		 * setIndeterminate/setCancelable/setOnCancelListener, show() it, and
		 * return the visible instance. setIndeterminate/setProgressStyle/
		 * setProgress/setMax are fork stubs (no GTK spinner wiring), but the
		 * dialog itself displays with its text like any AlertDialog. */
		ProgressDialog dialog = new ProgressDialog(context);
		if (title != null)
			dialog.setTitle(title);
		dialog.setMessage(message);
		dialog.setIndeterminate(indeterminate);
		dialog.setCancelable(cancelable);
		if (cancelListener != null)
			dialog.setOnCancelListener(cancelListener);
		dialog.show();
		return dialog;
	}
}
