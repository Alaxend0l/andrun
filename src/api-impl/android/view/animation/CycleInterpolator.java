package android.view.animation;

/* AOSP CycleInterpolator: repeats the linear ramp `cycles` times,
 * i.e. sin-free sawtooth (cycles * input) mod 1.0. */
public class CycleInterpolator extends BaseInterpolator {

	private final float mCycles;

	public CycleInterpolator(float cycles) {
		mCycles = cycles;
	}

	@Override
	public float getInterpolation(float input) {
		return (mCycles * input) % 1.0f;
	}
}
