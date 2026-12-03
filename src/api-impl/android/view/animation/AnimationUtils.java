package android.view.animation;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;

import org.xmlpull.v1.XmlPullParser;

public class AnimationUtils {
	public static Animation loadAnimation(Context context, int dummy) { return new Animation(); }

	public static long currentAnimationTimeMillis() {
		return System.currentTimeMillis();
	}

	public static Interpolator loadInterpolator(Context context, int id) throws Resources.NotFoundException {
		/* AOSP parses the drawable XML named by `id` and returns the
		 * interpolator its root tag names: <accelerateInterpolator
		 * factor=f>, <anticipateInterpolator>, <bounceInterpolator>,
		 * <cycleInterpolator cycles=c>, <decelerateInterpolator>,
		 * <linearInterpolator>, <overshootInterpolator>, or
		 * <pathInterpolator controlX1= controlY1= controlX2= controlY2=>
		 * (2- or 4-point cubic). Material's MotionSpec resolves every
		 * m3_motion_easings_* name to a <pathInterpolator>, so the old
		 * `return null` (pre-D26 convenience stub) put a null
		 * TimeInterpolator into animator property setters and the
		 * save-spinner animator NPE'd (BaseMotionStrategy$1.set).
		 * AOSP loadInterpolator(Context, int) is API 21 and does not
		 * apply a theme; the (Context, Resources, int) overload
		 * AnimatorInflater reaches does not exist in the public API. */
		XmlResourceParser parser = context.getResources().getAnimation(id);
		try {
			while (parser.getEventType() != XmlResourceParser.START_TAG)
				parser.next();
			String name = parser.getName();
			switch (name) {
				case "accelerateDecelerateInterpolator":
					return new AccelerateDecelerateInterpolator();
				case "accelerateInterpolator":
					return new AccelerateInterpolator(parseFloat(parser, "factor", 1.0f));
				case "anticipateInterpolator":
					return new AnticipateInterpolator(parseFloat(parser, "tension", 2.0f));
				case "anticipateOvershootInterpolator":
					/* AOSP: extraTension defaults to 1.0 and the
					 * (tension, extraTension) ctor multiplies them;
					 * the fork's ctor already folds in AOSP's own
					 * 1.5 base factor. */
					return new AnticipateOvershootInterpolator(
					    parseFloat(parser, "tension", 2.0f),
					    parseFloat(parser, "extraTension", 1.0f));
				case "bounceInterpolator":
					return new BounceInterpolator();
				case "cycleInterpolator":
					return new CycleInterpolator(parseFloat(parser, "cycles", 1.0f));
				case "decelerateInterpolator":
					return new DecelerateInterpolator(parseFloat(parser, "factor", 1.0f));
				case "linearInterpolator":
					return new LinearInterpolator();
				case "overshootInterpolator":
					return new OvershootInterpolator(parseFloat(parser, "tension", 2.0f));
				case "pathInterpolator": {
					float x1 = parseFloat(parser, "controlX1", 0.42f);
					float y1 = parseFloat(parser, "controlY1", 0.0f);
					if (parser.getAttributeValue(null, "controlX2") != null) {
						return new PathInterpolator(x1, y1,
						    parseFloat(parser, "controlX2", 0.58f),
						    parseFloat(parser, "controlY2", 1.0f));
					}
					return new PathInterpolator(x1, y1);
				}
				default:
					throw new Resources.NotFoundException("Unknown interpolator tag: " + name);
			}
		} catch (Exception e) {
			throw new Resources.NotFoundException("Cannot load interpolator: " + e.getMessage());
		} finally {
			parser.close();
		}
	}

	private static float parseFloat(XmlPullParser parser, String attr, float def) {
		String v = parser.getAttributeValue(null, attr);
		if (v == null)
			return def;
		try {
			return Float.parseFloat(v);
		} catch (NumberFormatException e) {
			return def;
		}
	}
}
