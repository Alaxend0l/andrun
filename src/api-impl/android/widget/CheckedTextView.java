package android.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;

public class CheckedTextView extends TextView {

	/* AOSP mCheckMark: the drawable set via setCheckMarkDrawable;
	 * getCheckMarkDrawable() (API 23) returns it, null when unset. ATL
	 * never draws it (setChecked is a no-op — no check state exists),
	 * but the getter must report what the setter was given: apps
	 * (material navigation item views) read it back to size/align the
	 * check mark. */
	private Drawable mCheckMark;

	public CheckedTextView(Context context) {
		super(context);
	}

	public CheckedTextView(Context context, AttributeSet attributeSet) {
		super(context, attributeSet);
	}

	public void setChecked(boolean checked) {}

	public void setCheckMarkDrawable(Drawable d) {
		mCheckMark = d;
	}

	public Drawable getCheckMarkDrawable() {
		return mCheckMark;
	}
}
