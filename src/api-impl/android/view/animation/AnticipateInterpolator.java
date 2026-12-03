package android.view.animation;

/* AOSP AnticipateInterpolator: pulls back slightly before accelerating
 * into the target: factor = 1 + tension; t*t*((factor+1)*t - factor). */
public class AnticipateInterpolator extends BaseInterpolator {

	private final float mTension;

	public AnticipateInterpolator() {
		mTension = 2.0f;
	}

	public AnticipateInterpolator(float tension) {
		mTension = tension;
	}

	@Override
	public float getInterpolation(float input) {
		final float factor = mTension + 1.0f;
		return input * input * (factor * input - mTension);
	}
}
