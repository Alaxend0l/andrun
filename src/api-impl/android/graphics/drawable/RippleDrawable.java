package android.graphics.drawable;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import com.android.internal.R;

public class RippleDrawable extends LayerDrawable {

	public RippleDrawable(ColorStateList colorStateList, Drawable drawable, Drawable drawable2) {
		/* D26: ATL has no ripple animation subsystem (no constant-size
		 * ripple state animator on the GTK scene graph), so the ripple
		 * color (colorStateList) and the mask layer (drawable2) have
		 * nothing to animate and are not stored; the content drawable
		 * is kept as the single layer and the pressed state is drawn
		 * statically. */
		super(drawable == null ? new Drawable[] {} : new Drawable[] {drawable});
	}

	RippleDrawable() {}

	/* D26: no-op for the same reason as the constructor: the color only
	 * parameterizes the missing ripple animation; no AOSP field backs it,
	 * and there is no getter to contradict. */
	public void setColor(ColorStateList colorStateList) {}

	/* AOSP: ripple radius in px, RADIUS_AUTO (-1) = from the bounds. Stored; ATL
	 * draws the pressed state without the ripple animation. */
	private int radius = -1;

	public void setRadius(int radius) {
		this.radius = radius;
		invalidateSelf();
	}

	/* the pre-API-23 hidden name, still called through reflection by Material */
	public void setMaxRadius(int maxRadius) {
		setRadius(maxRadius);
	}

	public int getRadius() {
		return radius;
	}

	@Override
	public void draw(Canvas canvas) {
		final ChildDrawable[] array = mLayerState.mChildren;
		final int N = mLayerState.mNum;
		for (int i = 0; i < N; i++) {
			/* LayerDrawable.inflate may leave id-only <item> placeholder
			 * layers with a null mDrawable (AnkiDroid study screen, run
			 * anki-nl6: NPE @ RippleDrawable.draw line 41); AOSP skips
			 * them when drawing. */
			if (array[i].mId != R.id.mask && array[i].mDrawable != null)
				array[i].mDrawable.draw(canvas);
		}
	}
}
